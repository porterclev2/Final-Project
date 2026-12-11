package telescope;

import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import common.events.ObservationCompleted;
import common.events.ObservationStarted;
import common.events.ObservationTask;
import common.events.TelescopeStatusChanged;
import common.messaging.EventPublisher;
import common.messaging.Routing;
import telescope.command.ObservationSequencer;
import telescope.hardware.FaultInjector;
import telescope.hardware.Mount;
import telescope.hardware.ScaledPacer;
import telescope.hardware.TelescopeFaultException;

@Component
public class TelescopeWorker {

    private static final Logger log = LoggerFactory.getLogger(TelescopeWorker.class);

    private final Telescope telescope;
    private final ObservationSequencer sequencer;
    private final EventPublisher publisher;
    private final double recoverySeconds;

    @Autowired
    public TelescopeWorker(EventPublisher publisher, @Value("${telescope.id}") String telescopeId,
            @Value("${telescope.time-scale}") double timeScale, @Value("${telescope.fault-rate}") double faultRate,
            @Value("${telescope.recovery-seconds}") double recoverySeconds) {
        this.telescope = new Telescope(telescopeId, new Mount(2.0), new ScaledPacer(timeScale),
                new FaultInjector(faultRate, new Random()), publisher);
        this.sequencer = new ObservationSequencer(telescope);
        this.publisher = publisher;
        this.recoverySeconds = recoverySeconds * timeScale;
    }

    public TelescopeWorker(Telescope telescope, ObservationSequencer sequencer, EventPublisher publisher, double recoverySeconds) {
        this.telescope = telescope;
        this.sequencer = sequencer;
        this.publisher = publisher;
        this.recoverySeconds = recoverySeconds;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void announce() {
        try {
            publisher.publish(Routing.TELESCOPE_STATUS, TelescopeStatusChanged.of(telescope.id(), telescope.mode(), null));
        } catch (AmqpException e) {
            log.warn("Could not publish {} status: {}", telescope.mode(), e.getMessage());
        }
    }

    @RabbitListener(queues = Routing.TASK_QUEUE)
    public void onTask(ObservationTask task, @Header(name = AmqpHeaders.REDELIVERED, required = false) boolean redelivered) {
        publisher.publish(Routing.OBSERVATION_STARTED, ObservationStarted.of(task.taskId(), telescope.id()));
        telescope.startTask(task.taskId());
        try {
            int taken = sequencer.run(ObservationSequencer.commandsFor(task));
            publisher.publish(Routing.OBSERVATION_COMPLETED,
                    ObservationCompleted.of(task.taskId(), telescope.id(), taken, true, "Took " + taken + " exposures"));
        } catch (TelescopeFaultException e) {
            log.warn("{} faulted on task {}: {}", telescope.id(), task.taskId(), e.getMessage());
            try {
                Thread.sleep((long) (recoverySeconds * 1000));
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
            telescope.recover();
            if (!redelivered) {
                throw e;
            }
            int taken = (int) sequencer.log().stream().filter(entry -> entry.startsWith("Expose ")).count();
            publisher.publish(Routing.OBSERVATION_COMPLETED,
                    ObservationCompleted.of(task.taskId(), telescope.id(), taken, false, e.getMessage()));
        } finally {
            telescope.finishTask();
        }
    }
}
