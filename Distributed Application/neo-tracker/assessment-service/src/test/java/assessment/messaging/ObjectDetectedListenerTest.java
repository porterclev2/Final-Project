package assessment.messaging;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import assessment.Assessment;
import assessment.AssessmentService;
import common.events.ObjectDetected;
import common.events.ObjectKind;

public class ObjectDetectedListenerTest {

    AssessmentService service = mock(AssessmentService.class);
    ObjectDetectedListener listener = new ObjectDetectedListener(service);
    ObjectDetected event = ObjectDetected.of("3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.EPOCH, 97.25, 312455.1, 14.2,
            false, null);

    @Test
    public void testConstructor() {
        assertNotNull(new ObjectDetectedListener(service));
    }

    @Test
    public void testOnObjectDetectedAssesses() {
        listener.onObjectDetected(event);
        verify(service).assess(event);
    }

    @Test
    public void testDuplicateIsSkipped() {
        listener.onObjectDetected(event);
        listener.onObjectDetected(event);
        verify(service, times(1)).assess(event);
    }

    @Test
    public void testFailureIsDeadLettered() {
        IllegalStateException cause = new IllegalStateException("broken");
        when(service.assess(event)).thenThrow(cause);
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onObjectDetected(event));
        assertSame(cause, rejected.getCause());
    }

    @Test
    public void testFailedEventCanBeRetried() {
        when(service.assess(event)).thenThrow(new IllegalStateException("broken")).thenReturn(new Assessment());
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> listener.onObjectDetected(event));
        listener.onObjectDetected(event);
        verify(service, times(2)).assess(event);
    }
}
