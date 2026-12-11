package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import common.events.TaskStatus;

public class TaskViewTest {

    TaskView taskView = new TaskView();

    @Test
    public void testConstructor() {
        assertNull(taskView.getTaskId());
        assertNull(taskView.getObjectId());
        assertNull(taskView.getTargetName());
        assertNull(taskView.getStatus());
        assertNull(taskView.getTelescopeId());
        assertNull(taskView.getUpdatedAt());
    }

    @Test
    public void testTaskId() {
        taskView.setTaskId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000001"), taskView.getTaskId());
    }

    @Test
    public void testObjectId() {
        taskView.setObjectId("3901001");
        assertEquals("3901001", taskView.getObjectId());
    }

    @Test
    public void testTargetName() {
        taskView.setTargetName("(2026 XA1)");
        assertEquals("(2026 XA1)", taskView.getTargetName());
    }

    @Test
    public void testStatus() {
        taskView.setStatus(TaskStatus.COMPLETED);
        assertEquals(TaskStatus.COMPLETED, taskView.getStatus());
    }

    @Test
    public void testTelescopeId() {
        taskView.setTelescopeId("scope-1");
        assertEquals("scope-1", taskView.getTelescopeId());
    }

    @Test
    public void testUpdatedAt() {
        taskView.setUpdatedAt(Instant.parse("2026-12-11T06:42:00Z"));
        assertEquals(Instant.parse("2026-12-11T06:42:00Z"), taskView.getUpdatedAt());
    }
}
