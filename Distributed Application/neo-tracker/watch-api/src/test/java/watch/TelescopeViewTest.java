package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import common.events.TelescopeMode;

public class TelescopeViewTest {

    TelescopeView telescopeView = new TelescopeView();

    @Test
    public void testConstructor() {
        assertNull(telescopeView.getTelescopeId());
        assertNull(telescopeView.getMode());
        assertNull(telescopeView.getTaskId());
        assertNull(telescopeView.getUpdatedAt());
    }

    @Test
    public void testTelescopeId() {
        telescopeView.setTelescopeId("scope-1");
        assertEquals("scope-1", telescopeView.getTelescopeId());
    }

    @Test
    public void testMode() {
        telescopeView.setMode(TelescopeMode.EXPOSING);
        assertEquals(TelescopeMode.EXPOSING, telescopeView.getMode());
    }

    @Test
    public void testTaskId() {
        telescopeView.setTaskId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000001"), telescopeView.getTaskId());
    }

    @Test
    public void testUpdatedAt() {
        telescopeView.setUpdatedAt(Instant.parse("2026-12-11T06:42:00Z"));
        assertEquals(Instant.parse("2026-12-11T06:42:00Z"), telescopeView.getUpdatedAt());
    }
}
