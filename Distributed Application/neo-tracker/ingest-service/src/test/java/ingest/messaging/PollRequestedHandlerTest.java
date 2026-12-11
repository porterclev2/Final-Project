package ingest.messaging;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import common.messaging.EventHandler;
import common.events.PollRequested;
import ingest.IngestService;

public class PollRequestedHandlerTest {

    IngestService service = mock(IngestService.class);
    PollRequestedHandler handler = new PollRequestedHandler(service);
    PollRequested event = PollRequested.of(UUID.randomUUID(), LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-17"));

    @Test
    public void testConstructor() {
        assertInstanceOf(EventHandler.class, new PollRequestedHandler(service));
    }

    @Test
    public void testHandleCallsService() {
        handler.handle(event);
        verify(service).poll(event.pollId(), event.from(), event.to());
    }

    @Test
    public void testReceiveRunsOnEvent() {
        handler.receive(event);
        handler.receive(event);
        verify(service, times(1)).poll(event.pollId(), event.from(), event.to());
    }

    @Test
    public void testReceiveDeadLettersFailure() {
        IllegalStateException cause = new IllegalStateException("broken");
        doThrow(cause).when(service).poll(event.pollId(), event.from(), event.to());
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> handler.receive(event));
        assertSame(cause, rejected.getCause());
        assertNotNull(rejected.getMessage());
    }
}
