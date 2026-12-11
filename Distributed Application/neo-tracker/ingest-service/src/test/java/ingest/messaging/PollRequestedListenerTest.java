package ingest.messaging;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import common.events.PollRequested;
import ingest.IngestService;

public class PollRequestedListenerTest {

    IngestService service = mock(IngestService.class);
    PollRequestedListener listener = new PollRequestedListener(service);
    PollRequested event = PollRequested.of(UUID.randomUUID(), LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-17"));

    @Test
    public void testConstructor() {
        assertNotNull(new PollRequestedListener(service));
    }

    @Test
    public void testOnPollRequestedPolls() {
        listener.onPollRequested(event);
        verify(service).poll(event.pollId(), event.from(), event.to());
    }

    @Test
    public void testDuplicateIsSkipped() {
        listener.onPollRequested(event);
        listener.onPollRequested(event);
        verify(service, times(1)).poll(event.pollId(), event.from(), event.to());
    }

    @Test
    public void testFailureIsDeadLettered() {
        IllegalStateException cause = new IllegalStateException("broken");
        when(service.poll(event.pollId(), event.from(), event.to())).thenThrow(cause);
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onPollRequested(event));
        assertSame(cause, rejected.getCause());
    }

    @Test
    public void testFailedEventCanBeRetried() {
        when(service.poll(event.pollId(), event.from(), event.to())).thenThrow(new IllegalStateException("broken")).thenReturn(7);
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> listener.onPollRequested(event));
        listener.onPollRequested(event);
        verify(service, times(2)).poll(event.pollId(), event.from(), event.to());
    }
}
