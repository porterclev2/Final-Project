package tasking.messaging;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import common.events.ObservationCompleted;
import tasking.TaskingService;

public class ObservationCompletedListenerTest {

    TaskingService service = mock(TaskingService.class);
    ObservationCompletedListener listener = new ObservationCompletedListener(service);
    ObservationCompleted event = ObservationCompleted.of(UUID.randomUUID(), "scope-1", 3, true, "done");

    @Test
    public void testConstructor() {
        assertNotNull(new ObservationCompletedListener(service));
    }

    @Test
    public void testOnObservationCompletedCallsService() {
        listener.onObservationCompleted(event);
        verify(service).onCompleted(event);
    }

    @Test
    public void testDuplicateIsSkipped() {
        listener.onObservationCompleted(event);
        listener.onObservationCompleted(event);
        verify(service, times(1)).onCompleted(event);
    }

    @Test
    public void testFailureIsDeadLettered() {
        IllegalStateException cause = new IllegalStateException("broken");
        doThrow(cause).when(service).onCompleted(event);
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onObservationCompleted(event));
        assertSame(cause, rejected.getCause());
    }

    @Test
    public void testFailedEventCanBeRetried() {
        doThrow(new IllegalStateException("broken")).doNothing().when(service).onCompleted(event);
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> listener.onObservationCompleted(event));
        listener.onObservationCompleted(event);
        verify(service, times(2)).onCompleted(event);
    }
}
