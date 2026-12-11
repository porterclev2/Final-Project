package watch.messaging;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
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

import common.messaging.EventHandler;
import common.events.TaskStatus;
import common.events.TaskStatusChanged;
import watch.WatchService;

public class TaskStatusHandlerTest {

    WatchService service = mock(WatchService.class);
    TaskStatusHandler handler = new TaskStatusHandler(service);
    TaskStatusChanged event = TaskStatusChanged.of(UUID.randomUUID(), "3901001", "(2026 XA1)", TaskStatus.QUEUED, null);

    @Test
    public void testConstructor() {
        assertInstanceOf(EventHandler.class, new TaskStatusHandler(service));
    }

    @Test
    public void testHandleCallsService() {
        handler.handle(event);
        verify(service).recordTask(event);
    }

    @Test
    public void testReceiveRunsOnEvent() {
        handler.receive(event);
        handler.receive(event);
        verify(service, times(1)).recordTask(event);
    }

    @Test
    public void testReceiveDeadLettersFailure() {
        IllegalStateException cause = new IllegalStateException("broken");
        doThrow(cause).when(service).recordTask(event);
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> handler.receive(event));
        assertSame(cause, rejected.getCause());
        assertNotNull(rejected.getMessage());
    }
}
