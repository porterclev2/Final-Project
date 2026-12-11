package common.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import common.events.ObservationStarted;

public class EventHandlerTest {

    static class RecordingHandler extends EventHandler<ObservationStarted> {

        final List<ObservationStarted> handled = new ArrayList<>();
        RuntimeException failure;

        RecordingHandler() {
        }

        RecordingHandler(ProcessedEventStore store) {
            super(store);
        }

        @Override
        protected void handle(ObservationStarted event) {
            if (failure != null) {
                RuntimeException toThrow = failure;
                failure = null;
                throw toThrow;
            }
            handled.add(event);
        }
    }

    ObservationStarted event = ObservationStarted.of(UUID.randomUUID(), "scope-1");

    @Test
    public void testDefaultConstructorUsesBoundedStore() {
        RecordingHandler handler = new RecordingHandler();
        handler.onEvent(event);
        handler.onEvent(event);
        assertEquals(List.of(event), handler.handled);
    }

    @Test
    public void testOnEventHandlesAndRemembers() {
        BoundedProcessedEventStore store = new BoundedProcessedEventStore(10);
        RecordingHandler handler = new RecordingHandler(store);
        handler.onEvent(event);
        assertEquals(List.of(event), handler.handled);
        assertTrue(store.contains(event.eventId()));
    }

    @Test
    public void testOnEventSkipsDuplicates() {
        BoundedProcessedEventStore store = new BoundedProcessedEventStore(10);
        store.add(event.eventId());
        RecordingHandler handler = new RecordingHandler(store);
        handler.onEvent(event);
        assertTrue(handler.handled.isEmpty());
    }

    @Test
    public void testFailureIsRejectedAndNotRemembered() {
        BoundedProcessedEventStore store = new BoundedProcessedEventStore(10);
        RecordingHandler handler = new RecordingHandler(store);
        IllegalStateException cause = new IllegalStateException("broken");
        handler.failure = cause;
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> handler.onEvent(event));
        assertSame(cause, rejected.getCause());
        assertFalse(store.contains(event.eventId()));
        handler.onEvent(event);
        assertEquals(List.of(event), handler.handled);
    }
}
