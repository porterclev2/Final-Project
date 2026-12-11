package tasking.messaging;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import common.events.ObservationRequested;
import tasking.TaskingService;

public class ObservationRequestedListenerTest {

    TaskingService service = mock(TaskingService.class);
    ObservationRequestedListener listener = new ObservationRequestedListener(service);
    ObservationRequested event = ObservationRequested.of("3901005", "(2026 XE3)", "analyst");

    @Test
    public void testConstructor() {
        assertNotNull(new ObservationRequestedListener(service));
    }

    @Test
    public void testOnObservationRequestedCallsService() {
        listener.onObservationRequested(event);
        verify(service).onRequested(event);
    }

    @Test
    public void testDuplicateIsSkipped() {
        listener.onObservationRequested(event);
        listener.onObservationRequested(event);
        verify(service, times(1)).onRequested(event);
    }

    @Test
    public void testFailureIsDeadLettered() {
        IllegalStateException cause = new IllegalStateException("broken");
        doThrow(cause).when(service).onRequested(event);
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onObservationRequested(event));
        assertSame(cause, rejected.getCause());
    }

    @Test
    public void testFailedEventCanBeRetried() {
        doThrow(new IllegalStateException("broken")).doNothing().when(service).onRequested(event);
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> listener.onObservationRequested(event));
        listener.onObservationRequested(event);
        verify(service, times(2)).onRequested(event);
    }
}
