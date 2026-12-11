package ingest.messaging;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.PollRequested;
import ingest.IngestService;

@Component
public class PollRequestedListener {

    private static final Logger log = LoggerFactory.getLogger(PollRequestedListener.class);

    private final IngestService service;
    private final Set<UUID> processed = ConcurrentHashMap.newKeySet();

    public PollRequestedListener(IngestService service) {
        this.service = service;
    }

    @RabbitListener(queues = "ingest.poll-requested")
    public void onPollRequested(PollRequested event) {
        log.info("Received {}", event);
        if (processed.contains(event.eventId())) {
            log.info("Skipping duplicate event {}", event.eventId());
            return;
        }
        try {
            service.poll(event.pollId(), event.from(), event.to());
            processed.add(event.eventId());
        } catch (RuntimeException e) {
            log.error("Failed to handle event {}", event.eventId(), e);
            throw new AmqpRejectAndDontRequeueException("Failed to handle event " + event.eventId(), e);
        }
    }
}
