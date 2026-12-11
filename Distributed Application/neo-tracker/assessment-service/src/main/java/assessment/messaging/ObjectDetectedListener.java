package assessment.messaging;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import assessment.AssessmentService;
import common.events.ObjectDetected;

@Component
public class ObjectDetectedListener {

    private static final Logger log = LoggerFactory.getLogger(ObjectDetectedListener.class);

    private final AssessmentService service;
    private final Set<UUID> processed = ConcurrentHashMap.newKeySet();

    public ObjectDetectedListener(AssessmentService service) {
        this.service = service;
    }

    @RabbitListener(queues = "assessment.object-detected")
    public void onObjectDetected(ObjectDetected event) {
        log.info("Received {}", event);
        if (processed.contains(event.eventId())) {
            log.info("Skipping duplicate event {}", event.eventId());
            return;
        }
        try {
            service.assess(event);
            processed.add(event.eventId());
        } catch (RuntimeException e) {
            log.error("Failed to handle event {}", event.eventId(), e);
            throw new AmqpRejectAndDontRequeueException("Failed to handle event " + event.eventId(), e);
        }
    }
}
