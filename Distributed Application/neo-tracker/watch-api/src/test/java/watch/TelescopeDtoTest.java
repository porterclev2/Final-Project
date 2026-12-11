package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

public class TelescopeDtoTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    Instant when = Instant.parse("2026-12-10T00:00:00Z");

    TelescopeDto dto = new TelescopeDto("scope-1", "EXPOSING", id, when);

    @Test
    public void testAccessors() {
        assertEquals("scope-1", dto.telescopeId());
        assertEquals("EXPOSING", dto.status());
        assertEquals(id, dto.taskId());
        assertEquals(when, dto.updatedAt());
    }

    @Test
    public void testEquals() {
        assertEquals(new TelescopeDto("scope-1", "EXPOSING", id, when), dto);
        assertNotEquals(new TelescopeDto("scope-1", "PARKED", null, when), dto);
    }

    @Test
    public void testToString() {
        assertEquals("TelescopeDto[telescopeId=scope-1, status=EXPOSING, taskId=00000000-0000-0000-0000-000000000001, updatedAt=2026-12-10T00:00:00Z]", dto.toString());
    }
}
