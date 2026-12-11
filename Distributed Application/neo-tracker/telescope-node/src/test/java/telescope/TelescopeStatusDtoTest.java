package telescope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

public class TelescopeStatusDtoTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    Instant when = Instant.parse("2026-12-10T00:00:00Z");
    TelescopeStatusDto dto = new TelescopeStatusDto("scope-1", "SLEWING", id, when);

    @Test
    public void testAccessors() {
        assertEquals("scope-1", dto.telescopeId());
        assertEquals("SLEWING", dto.status());
        assertEquals(id, dto.taskId());
        assertEquals(when, dto.updatedAt());
    }

    @Test
    public void testEquals() {
        assertEquals(new TelescopeStatusDto("scope-1", "SLEWING", id, when), dto);
        assertNotEquals(new TelescopeStatusDto("scope-1", "PARKED", id, when), dto);
    }

    @Test
    public void testToString() {
        assertEquals("TelescopeStatusDto[telescopeId=scope-1, status=SLEWING, taskId=00000000-0000-0000-0000-000000000001, updatedAt=2026-12-10T00:00:00Z]", dto.toString());
    }
}
