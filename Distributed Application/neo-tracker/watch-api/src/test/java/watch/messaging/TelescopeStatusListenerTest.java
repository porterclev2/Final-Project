package watch.messaging;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import common.events.TelescopeMode;
import common.events.TelescopeStatusChanged;
import watch.WatchService;

public class TelescopeStatusListenerTest {

    WatchService service = mock(WatchService.class);
    TelescopeStatusListener listener = new TelescopeStatusListener(service);
    TelescopeStatusChanged event = TelescopeStatusChanged.of("scope-1", TelescopeMode.PARKED, null);

    @Test
    public void testConstructor() {
        assertNotNull(new TelescopeStatusListener(service));
    }

    @Test
    public void testOnTelescopeStatusCallsService() {
        listener.onTelescopeStatus(event);
        verify(service).recordTelescope(event);
    }

    @Test
    public void testDuplicateIsSkipped() {
        listener.onTelescopeStatus(event);
        listener.onTelescopeStatus(event);
        verify(service, times(1)).recordTelescope(event);
    }

    @Test
    public void testFailureIsDeadLettered() {
        IllegalStateException cause = new IllegalStateException("broken");
        doThrow(cause).when(service).recordTelescope(event);
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onTelescopeStatus(event));
        assertSame(cause, rejected.getCause());
    }

    @Test
    public void testFailedEventCanBeRetried() {
        doThrow(new IllegalStateException("broken")).doNothing().when(service).recordTelescope(event);
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> listener.onTelescopeStatus(event));
        listener.onTelescopeStatus(event);
        verify(service, times(2)).recordTelescope(event);
    }
}
