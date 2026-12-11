package telescope;

import java.time.Instant;
import java.util.Random;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class TelescopeWorker {

    private static final Logger log = LoggerFactory.getLogger(TelescopeWorker.class);

    private final String telescopeId;
    private final RabbitTemplate rabbit;
    private final RestTemplate rest;
    private final String taskingUrl;
    private final double timeScale;
    private final double faultRate;
    private final double recoverySeconds;
    private final Random random = new Random();
    private String status = "PARKED";
    private UUID currentTask;
    private double azimuth;
    private double altitude;

    public TelescopeWorker(RabbitTemplate rabbit, RestTemplateBuilder builder, @Value("${telescope.id}") String telescopeId,
            @Value("${telescope.tasking-url}") String taskingUrl, @Value("${telescope.time-scale}") double timeScale,
            @Value("${telescope.fault-rate}") double faultRate, @Value("${telescope.recovery-seconds}") double recoverySeconds) {
        this.rabbit = rabbit;
        this.rest = builder.build();
        this.telescopeId = telescopeId;
        this.taskingUrl = taskingUrl;
        this.timeScale = timeScale;
        this.faultRate = faultRate;
        this.recoverySeconds = recoverySeconds;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void announce() {
        setStatus(status, null);
    }

    @RabbitListener(queues = "telescope.tasks")
    public void onTask(TaskMessage task, @Header(name = AmqpHeaders.REDELIVERED, required = false) boolean redelivered) {
        currentTask = task.taskId();
        int taken = 0;
        try {
            setStatus("SLEWING", currentTask);
            slewTo(task.targetName());
            setStatus("TRACKING", currentTask);
            for (int i = 0; i < task.exposures(); i++) {
                if (status.equals("FAULT")) {
                    throw new IllegalStateException("Cannot expose while in FAULT");
                }
                if (random.nextDouble() < faultRate) {
                    throw new IllegalStateException("Fault during exposure " + (i + 1));
                }
                setStatus("EXPOSING", currentTask);
                pause(task.exposureSeconds());
                taken++;
                setStatus("TRACKING", currentTask);
            }
            setStatus("PARKED", null);
            rabbit.convertAndSend("telescope.results",
                    new ObservationResultDto(task.taskId(), telescopeId, taken, true, "Took " + taken + " exposures"));
        } catch (IllegalStateException e) {
            log.warn("{} faulted on task {}: {}", telescopeId, task.taskId(), e.getMessage());
            setStatus("FAULT", currentTask);
            pause(recoverySeconds);
            setStatus("PARKED", null);
            if (!redelivered) {
                throw e;
            }
            rabbit.convertAndSend("telescope.results",
                    new ObservationResultDto(task.taskId(), telescopeId, taken, false, e.getMessage()));
        } finally {
            currentTask = null;
        }
    }

    private void setStatus(String status, UUID taskId) {
        this.status = status;
        try {
            rest.postForEntity(taskingUrl + "/telescopes/{id}/status",
                    new TelescopeStatusDto(telescopeId, status, taskId, Instant.now()), Void.class, telescopeId);
        } catch (RestClientException e) {
            log.warn("Could not report {} to tasking-service: {}", status, e.getMessage());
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
