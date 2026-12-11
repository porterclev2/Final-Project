package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

public class TaskDtoTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    Instant when = Instant.parse("2026-12-10T00:00:00Z");

    TaskDto dto = new TaskDto(id, "3901001", "(2026 XA1)", "COMPLETED", "scope-1", when);

    @Test
    public void testAccessors() {
        assertEquals(id, dto.taskId());
        assertEquals("3901001", dto.objectId());
        assertEquals("(2026 XA1)", dto.targetName());
        assertEquals("COMPLETED", dto.status());
        assertEquals("scope-1", dto.telescopeId());
        assertEquals(when, dto.updatedAt());
    }

    @Test
    public void testEquals() {
        assertEquals(new TaskDto(id, "3901001", "(2026 XA1)", "COMPLETED", "scope-1", when), dto);
        assertNotEquals(new TaskDto(id, "3901001", "(2026 XA1)", "QUEUED", null, when), dto);
    }

    @Test
    public void testToString() {
        assertEquals("TaskDto[taskId=00000000-0000-0000-0000-000000000001, objectId=3901001, targetName=(2026 XA1), status=COMPLETED, telescopeId=scope-1, updatedAt=2026-12-10T00:00:00Z]", dto.toString());
    }
}
