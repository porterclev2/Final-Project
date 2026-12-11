package watch.messaging;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.TelescopeStatusChanged;
import watch.WatchService;

@Component
public class TelescopeStatusListener {

    private static final Logger log = LoggerFactory.getLogger(TelescopeStatusListener.class);

    private final WatchService service;
    private final Set<UUID> processed = ConcurrentHashMap.newKeySet();

    public TelescopeStatusListener(WatchService service) {
        this.service = service;
    }

    @RabbitListener(queues = "watch.telescope-status")
    public void onTelescopeStatus(TelescopeStatusChanged event) {
        log.info("Received {}", event);
        if (processed.contains(event.eventId())) {
            log.info("Skipping duplicate event {}", event.eventId());
            return;
        }
        try {
            service.recordTelescope(event);
            processed.add(event.eventId());
        } catch (RuntimeException e) {
            log.error("Failed to handle event {}", event.eventId(), e);
            throw new AmqpRejectAndDontRequeueException("Failed to handle event " + event.eventId(), e);
        }
    }
}
