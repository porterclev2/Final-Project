package watch.messaging;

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
import common.events.TelescopeMode;
import common.events.TelescopeStatusChanged;
import watch.WatchService;

public class TelescopeStatusHandlerTest {

    WatchService service = mock(WatchService.class);
    TelescopeStatusHandler handler = new TelescopeStatusHandler(service);
    TelescopeStatusChanged event = TelescopeStatusChanged.of("scope-1", TelescopeMode.PARKED, null);

    @Test
    public void testConstructor() {
        assertInstanceOf(EventHandler.class, new TelescopeStatusHandler(service));
    }

    @Test
    public void testHandleCallsService() {
        handler.handle(event);
        verify(service).recordTelescope(event);
    }

    @Test
    public void testReceiveRunsOnEvent() {
        handler.receive(event);
        handler.receive(event);
        verify(service, times(1)).recordTelescope(event);
    }

    @Test
    public void testReceiveDeadLettersFailure() {
        IllegalStateException cause = new IllegalStateException("broken");
        doThrow(cause).when(service).recordTelescope(event);
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> handler.receive(event));
        assertSame(cause, rejected.getCause());
        assertNotNull(rejected.getMessage());
    }
}
