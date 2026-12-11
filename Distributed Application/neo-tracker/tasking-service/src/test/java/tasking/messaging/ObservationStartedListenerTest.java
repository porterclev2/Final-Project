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

import common.events.ObservationStarted;
import tasking.TaskingService;

public class ObservationStartedListenerTest {

    TaskingService service = mock(TaskingService.class);
    ObservationStartedListener listener = new ObservationStartedListener(service);
    ObservationStarted event = ObservationStarted.of(UUID.randomUUID(), "scope-1");

    @Test
    public void testConstructor() {
        assertNotNull(new ObservationStartedListener(service));
    }

    @Test
    public void testOnObservationStartedCallsService() {
        listener.onObservationStarted(event);
        verify(service).onStarted(event);
    }

    @Test
    public void testDuplicateIsSkipped() {
        listener.onObservationStarted(event);
        listener.onObservationStarted(event);
        verify(service, times(1)).onStarted(event);
    }

    @Test
    public void testFailureIsDeadLettered() {
        IllegalStateException cause = new IllegalStateException("broken");
        doThrow(cause).when(service).onStarted(event);
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onObservationStarted(event));
        assertSame(cause, rejected.getCause());
    }

    @Test
    public void testFailedEventCanBeRetried() {
        doThrow(new IllegalStateException("broken")).doNothing().when(service).onStarted(event);
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> listener.onObservationStarted(event));
        listener.onObservationStarted(event);
        verify(service, times(2)).onStarted(event);
    }
}
