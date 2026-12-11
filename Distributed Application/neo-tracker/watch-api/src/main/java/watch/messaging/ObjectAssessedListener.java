package watch.messaging;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.ObjectAssessed;
import watch.WatchService;

@Component
public class ObjectAssessedListener {

    private static final Logger log = LoggerFactory.getLogger(ObjectAssessedListener.class);

    private final WatchService service;
    private final Set<UUID> processed = ConcurrentHashMap.newKeySet();

    public ObjectAssessedListener(WatchService service) {
        this.service = service;
    }

    @RabbitListener(queues = "watch.object-assessed")
    public void onObjectAssessed(ObjectAssessed event) {
        log.info("Received {}", event);
        if (processed.contains(event.eventId())) {
            log.info("Skipping duplicate event {}", event.eventId());
            return;
        }
        try {
            service.recordAssessment(event);
            processed.add(event.eventId());
        } catch (RuntimeException e) {
            log.error("Failed to handle event {}", event.eventId(), e);
            throw new AmqpRejectAndDontRequeueException("Failed to handle event " + event.eventId(), e);
        }
    }
}
