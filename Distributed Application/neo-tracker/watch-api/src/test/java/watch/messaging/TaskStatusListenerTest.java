package watch.messaging;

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

import common.events.TaskStatus;
import common.events.TaskStatusChanged;
import watch.WatchService;

public class TaskStatusListenerTest {

    WatchService service = mock(WatchService.class);
    TaskStatusListener listener = new TaskStatusListener(service);
    TaskStatusChanged event = TaskStatusChanged.of(UUID.randomUUID(), "3901001", "(2026 XA1)", TaskStatus.QUEUED, null);

    @Test
    public void testConstructor() {
        assertNotNull(new TaskStatusListener(service));
    }

    @Test
    public void testOnTaskStatusCallsService() {
        listener.onTaskStatus(event);
        verify(service).recordTask(event);
    }

    @Test
    public void testDuplicateIsSkipped() {
        listener.onTaskStatus(event);
        listener.onTaskStatus(event);
        verify(service, times(1)).recordTask(event);
    }

    @Test
    public void testFailureIsDeadLettered() {
        IllegalStateException cause = new IllegalStateException("broken");
        doThrow(cause).when(service).recordTask(event);
        AmqpRejectAndDontRequeueException rejected = assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> listener.onTaskStatus(event));
        assertSame(cause, rejected.getCause());
    }

    @Test
    public void testFailedEventCanBeRetried() {
        doThrow(new IllegalStateException("broken")).doNothing().when(service).recordTask(event);
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> listener.onTaskStatus(event));
        listener.onTaskStatus(event);
        verify(service, times(2)).recordTask(event);
    }
}
