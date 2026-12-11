package common.events;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class TaskStatusTest {

    @Test
    public void testValues() {
        assertArrayEquals(new TaskStatus[] {TaskStatus.QUEUED, TaskStatus.IN_PROGRESS, TaskStatus.COMPLETED, TaskStatus.FAILED}, TaskStatus.values());
    }

    @Test
    public void testValueOf() {
        assertEquals(TaskStatus.QUEUED, TaskStatus.valueOf("QUEUED"));
    }
}
