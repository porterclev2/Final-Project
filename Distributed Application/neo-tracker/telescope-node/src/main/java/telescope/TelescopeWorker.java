package telescope;

import java.util.Random;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import common.events.ObservationCompleted;
import common.events.ObservationStarted;
import common.events.ObservationTask;
import common.events.TelescopeMode;
import common.events.TelescopeStatusChanged;
import common.messaging.EventPublisher;
import common.messaging.Routing;

@Component
public class TelescopeWorker {

    private static final Logger log = LoggerFactory.getLogger(TelescopeWorker.class);

    private final String telescopeId;
    private final EventPublisher publisher;
    private final double timeScale;
    private final double faultRate;
    private final double recoverySeconds;
    private final Random random = new Random();
    private TelescopeMode mode = TelescopeMode.PARKED;
    private UUID currentTask;
    private double azimuth;
    private double altitude;

    public TelescopeWorker(EventPublisher publisher, @Value("${telescope.id}") String telescopeId,
            @Value("${telescope.time-scale}") double timeScale, @Value("${telescope.fault-rate}") double faultRate,
            @Value("${telescope.recovery-seconds}") double recoverySeconds) {
        this.publisher = publisher;
        this.telescopeId = telescopeId;
        this.timeScale = timeScale;
        this.faultRate = faultRate;
        this.recoverySeconds = recoverySeconds;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void announce() {
        setMode(mode, null);
    }

    @RabbitListener(queues = Routing.TASK_QUEUE)
    public void onTask(ObservationTask task, @Header(name = AmqpHeaders.REDELIVERED, required = false) boolean redelivered) {
        currentTask = task.taskId();
        int taken = 0;
        publisher.publish(Routing.OBSERVATION_STARTED, ObservationStarted.of(task.taskId(), telescopeId));
        try {
            setMode(TelescopeMode.SLEWING, currentTask);
            slewTo(task.targetName());
            setMode(TelescopeMode.TRACKING, currentTask);
            for (int i = 0; i < task.exposures(); i++) {
                if (mode == TelescopeMode.FAULT) {
                    throw new IllegalStateException("Cannot expose while in FAULT");
                }
                if (random.nextDouble() < faultRate) {
                    throw new IllegalStateException("Fault during exposure " + (i + 1));
                }
                setMode(TelescopeMode.EXPOSING, currentTask);
                pause(task.exposureSeconds());
                taken++;
                setMode(TelescopeMode.TRACKING, currentTask);
            }
            setMode(TelescopeMode.PARKED, null);
            publisher.publish(Routing.OBSERVATION_COMPLETED,
                    ObservationCompleted.of(task.taskId(), telescopeId, taken, true, "Took " + taken + " exposures"));
        } catch (IllegalStateException e) {
            log.warn("{} faulted on task {}: {}", telescopeId, task.taskId(), e.getMessage());
            setMode(TelescopeMode.FAULT, currentTask);
            pause(recoverySeconds);
            setMode(TelescopeMode.PARKED, null);
            if (!redelivered) {
                throw e;
            }
            publisher.publish(Routing.OBSERVATION_COMPLETED,
                    ObservationCompleted.of(task.taskId(), telescopeId, taken, false, e.getMessage()));
        } finally {
            currentTask = null;
        }
    }

    private void setMode(TelescopeMode mode, UUID taskId) {
        this.mode = mode;
        try {
            publisher.publish(Routing.TELESCOPE_STATUS, TelescopeStatusChanged.of(telescopeId, mode, taskId));
        } catch (AmqpException e) {
            log.warn("Could not publish {} status: {}", mode, e.getMessage());
        }
    }

    private void slewTo(String targetName) {
        int hash = Math.abs(targetName.hashCode());
        double targetAzimuth = hash % 360;
        double targetAltitude = 20 + (hash / 360) % 70;
        double angle = Math.max(Math.abs(targetAzimuth - azimuth), Math.abs(targetAltitude - altitude));
        pause(angle / 2.0);
        azimuth = targetAzimuth;
        altitude = targetAltitude;
    }

    private void pause(double seconds) {
        try {
            Thread.sleep((long) (seconds * timeScale * 1000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
