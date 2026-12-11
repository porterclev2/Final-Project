package tasking.messaging;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.ObservationCompleted;
import tasking.TaskingService;

@Component
public class ObservationCompletedListener {

    private static final Logger log = LoggerFactory.getLogger(ObservationCompletedListener.class);

    private final TaskingService service;
    private final Set<UUID> processed = ConcurrentHashMap.newKeySet();

    public ObservationCompletedListener(TaskingService service) {
        this.service = service;
    }

    @RabbitListener(queues = "tasking.observation-completed")
    public void onObservationCompleted(ObservationCompleted event) {
        log.info("Received {}", event);
        if (processed.contains(event.eventId())) {
            log.info("Skipping duplicate event {}", event.eventId());
            return;
        }
        try {
            service.onCompleted(event);
            processed.add(event.eventId());
        } catch (RuntimeException e) {
            log.error("Failed to handle event {}", event.eventId(), e);
            throw new AmqpRejectAndDontRequeueException("Failed to handle event " + event.eventId(), e);
        }
    }
}
