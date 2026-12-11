package tasking.messaging;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import common.messaging.EventHandler;
import common.events.ObservationRequested;
import tasking.TaskingService;

public class ObservationRequestedHandlerTest {

    TaskingService service = mock(TaskingService.class);
    ObservationRequestedHandler handler = new ObservationRequestedHandler(service);
    ObservationRequested event = ObservationRequested.of("3901005", "(2026 XE3)", "analyst");

    @Test
    public void testConstructor() {
        assertInstanceOf(EventHandler.class, new ObservationRequestedHandler(service));
    }

    @Test
    public void testHandleCallsService() {
        handler.handle(event);
        verify(service).onRequested(event);
    }

    @Test
    public void testReceiveRunsOnEvent() {
        handler.receive(event);
        handler.receive(event);
        verify(service, times(1)).onRequested(event);
    }

    @Test
    public void testReceiveDeadLettersFailure() {
        IllegalStateException cause = new IllegalStateException("broken");
        doThrow(cause).when(service).onRequested(event);
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> handler.receive(event));
        assertSame(cause, rejected.getCause());
        assertNotNull(rejected.getMessage());
    }
}
