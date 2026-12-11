package telescope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.UUID;

import org.junit.jupiter.api.Test;

public class TaskMessageTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    TaskMessage dto = new TaskMessage(id, "3901001", "(2026 XA1)", 9, 5, 20.0);

    @Test
    public void testAccessors() {
        assertEquals(id, dto.taskId());
        assertEquals("3901001", dto.objectId());
        assertEquals("(2026 XA1)", dto.targetName());
        assertEquals(9, dto.priority());
        assertEquals(5, dto.exposures());
        assertEquals(20.0, dto.exposureSeconds());
    }

    @Test
    public void testEquals() {
        assertEquals(new TaskMessage(id, "3901001", "(2026 XA1)", 9, 5, 20.0), dto);
        assertNotEquals(new TaskMessage(id, "3901001", "(2026 XA1)", 1, 5, 20.0), dto);
    }

    @Test
    public void testToString() {
        assertEquals("TaskMessage[taskId=00000000-0000-0000-0000-000000000001, objectId=3901001, targetName=(2026 XA1), priority=9, exposures=5, exposureSeconds=20.0]", dto.toString());
    }
}
