package common.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import common.events.Event;

public abstract class EventHandler<T extends Event> {

    private static final Logger log = LoggerFactory.getLogger(EventHandler.class);

    private final ProcessedEventStore processed;

    protected EventHandler() {
        this(new BoundedProcessedEventStore(10_000));
    }

    protected EventHandler(ProcessedEventStore processed) {
        this.processed = processed;
    }

    public final void onEvent(T event) {
        log.info("Received {}", event);
        if (processed.contains(event.eventId())) {
            log.info("Skipping duplicate event {}", event.eventId());
            return;
        }
        try {
            handle(event);
        } catch (RuntimeException e) {
            log.error("Failed to handle event {}", event.eventId(), e);
            throw new AmqpRejectAndDontRequeueException("Failed to handle event " + event.eventId(), e);
        }
        processed.add(event.eventId());
    }

    protected abstract void handle(T event);
}
