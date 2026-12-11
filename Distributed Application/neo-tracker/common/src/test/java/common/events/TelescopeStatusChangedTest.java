package common.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

public class TelescopeStatusChangedTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    Instant at = Instant.parse("2026-12-10T00:00:00Z");
    TelescopeStatusChanged event = new TelescopeStatusChanged(id, at, "scope-1", TelescopeMode.SLEWING, UUID.fromString("00000000-0000-0000-0000-000000000002"));

    @Test
    public void testAccessors() {
        assertEquals(id, event.eventId());
        assertEquals(at, event.occurredAt());
        assertEquals("scope-1", event.telescopeId());
        assertEquals(TelescopeMode.SLEWING, event.mode());
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000002"), event.taskId());
    }

    @Test
    public void testOf() {
        TelescopeStatusChanged made = TelescopeStatusChanged.of("scope-1", TelescopeMode.SLEWING, UUID.fromString("00000000-0000-0000-0000-000000000002"));
        assertNotNull(made.eventId());
        assertNotNull(made.occurredAt());
        assertNotEquals(TelescopeStatusChanged.of("scope-1", TelescopeMode.SLEWING, UUID.fromString("00000000-0000-0000-0000-000000000002")).eventId(), made.eventId());
        assertEquals(new TelescopeStatusChanged(made.eventId(), made.occurredAt(), "scope-1", TelescopeMode.SLEWING, UUID.fromString("00000000-0000-0000-0000-000000000002")), made);
    }

    @Test
    public void testEquals() {
        assertEquals(new TelescopeStatusChanged(id, at, "scope-1", TelescopeMode.SLEWING, UUID.fromString("00000000-0000-0000-0000-000000000002")), event);
        assertNotEquals(new TelescopeStatusChanged(UUID.randomUUID(), at, "scope-1", TelescopeMode.SLEWING, UUID.fromString("00000000-0000-0000-0000-000000000002")), event);
    }

    @Test
    public void testIsEvent() {
        Event asEvent = event;
        assertEquals(id, asEvent.eventId());
    }

    @Test
    public void testToString() {
        assertEquals("TelescopeStatusChanged[eventId=00000000-0000-0000-0000-000000000001, occurredAt=2026-12-10T00:00:00Z, telescopeId=scope-1, mode=SLEWING, taskId=00000000-0000-0000-0000-000000000002]", event.toString());
    }
}
