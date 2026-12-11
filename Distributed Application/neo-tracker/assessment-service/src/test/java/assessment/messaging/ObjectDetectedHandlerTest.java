package assessment.messaging;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import common.messaging.EventHandler;
import assessment.Assessment;
import assessment.AssessmentService;
import common.events.ObjectDetected;
import common.events.ObjectKind;

public class ObjectDetectedHandlerTest {

    AssessmentService service = mock(AssessmentService.class);
    ObjectDetectedHandler handler = new ObjectDetectedHandler(service);
    ObjectDetected event = ObjectDetected.of("3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.EPOCH, 97.25, 312455.1, 14.2, false, null);

    @Test
    public void testConstructor() {
        assertInstanceOf(EventHandler.class, new ObjectDetectedHandler(service));
    }

    @Test
    public void testHandleCallsService() {
        handler.handle(event);
        verify(service).assess(event);
    }

    @Test
    public void testReceiveRunsOnEvent() {
        handler.receive(event);
        handler.receive(event);
        verify(service, times(1)).assess(event);
    }

    @Test
    public void testReceiveDeadLettersFailure() {
        IllegalStateException cause = new IllegalStateException("broken");
        doThrow(cause).when(service).assess(event);
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> handler.receive(event));
        assertSame(cause, rejected.getCause());
        assertNotNull(rejected.getMessage());
    }
}
