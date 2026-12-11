package tasking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import common.events.ObservationTask;
import common.events.TaskStatus;

public class TaskRecordTest {

    TaskRecord task = new TaskRecord();

    @Test
    public void testConstructor() {
        assertNull(task.getTaskId());
        assertNull(task.getStatus());
        assertEquals(0, task.getPriority());
    }

    @Test
    public void testTaskId() {
        task.setTaskId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000001"), task.getTaskId());
    }

    @Test
    public void testObjectId() {
        task.setObjectId("3901001");
        assertEquals("3901001", task.getObjectId());
    }

    @Test
    public void testTargetName() {
        task.setTargetName("(2026 XA1)");
        assertEquals("(2026 XA1)", task.getTargetName());
    }

    @Test
    public void testPriority() {
        task.setPriority(9);
        assertEquals(9, task.getPriority());
    }

    @Test
    public void testExposures() {
        task.setExposures(5);
        assertEquals(5, task.getExposures());
    }

    @Test
    public void testExposureSeconds() {
        task.setExposureSeconds(20.0);
        assertEquals(20.0, task.getExposureSeconds());
    }

    @Test
    public void testStatus() {
        task.setStatus(TaskStatus.QUEUED);
        assertEquals(TaskStatus.QUEUED, task.getStatus());
    }

    @Test
    public void testTelescopeId() {
        task.setTelescopeId("scope-1");
        assertEquals("scope-1", task.getTelescopeId());
    }

    @Test
    public void testExposuresTaken() {
        task.setExposuresTaken(3);
        assertEquals(3, task.getExposuresTaken());
    }

    @Test
    public void testCreatedAt() {
        task.setCreatedAt(Instant.parse("2026-12-10T00:00:00Z"));
        assertEquals(Instant.parse("2026-12-10T00:00:00Z"), task.getCreatedAt());
    }

    @Test
    public void testUpdatedAt() {
        task.setUpdatedAt(Instant.parse("2026-12-10T00:01:00Z"));
        assertEquals(Instant.parse("2026-12-10T00:01:00Z"), task.getUpdatedAt());
    }

    @Test
    public void testToTask() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        task.setTaskId(id);
        task.setObjectId("3901001");
        task.setTargetName("(2026 XA1)");
        task.setPriority(9);
        task.setExposures(5);
        task.setExposureSeconds(20.0);
        ObservationTask message = task.toTask();
        assertEquals(new ObservationTask(message.eventId(), message.occurredAt(), id, "3901001", "(2026 XA1)", 9, 5, 20.0), message);
    }
}
