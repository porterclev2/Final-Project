package watch.messaging;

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

import common.events.ObjectAssessed;
import common.events.ObjectKind;
import common.events.ThreatLevel;
import watch.WatchService;

public class ObjectAssessedListenerTest {

    WatchService service = mock(WatchService.class);
    ObjectAssessedListener listener = new ObjectAssessedListener(service);
    ObjectAssessed event = ObjectAssessed.of("3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.EPOCH, 97.25, 312455.1, ThreatLevel.HIGH, "ImpactCorridorRule", "close");

    @Test
    public void testConstructor() {
        assertNotNull(new ObjectAssessedListener(service));
    }

    @Test
    public void testOnObjectAssessedCallsService() {
        listener.onObjectAssessed(event);
        verify(service).recordAssessment(event);
    }

    @Test
    public void testDuplicateIsSkipped() {
        listener.onObjectAssessed(event);
        listener.onObjectAssessed(event);
        verify(service, times(1)).recordAssessment(event);
    }

    @Test
    public void testFailureIsDeadLettered() {
        IllegalStateException cause = new IllegalStateException("broken");
        doThrow(cause).when(service).recordAssessment(event);
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onObjectAssessed(event));
        assertSame(cause, rejected.getCause());
    }

    @Test
    public void testFailedEventCanBeRetried() {
        doThrow(new IllegalStateException("broken")).doNothing().when(service).recordAssessment(event);
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> listener.onObjectAssessed(event));
        listener.onObjectAssessed(event);
        verify(service, times(2)).recordAssessment(event);
    }
}
