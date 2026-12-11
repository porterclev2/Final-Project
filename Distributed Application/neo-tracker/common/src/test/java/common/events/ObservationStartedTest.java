package common.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

public class ObservationStartedTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    Instant at = Instant.parse("2026-12-10T00:00:00Z");
    ObservationStarted event = new ObservationStarted(id, at, UUID.fromString("00000000-0000-0000-0000-000000000002"), "scope-1");

    @Test
    public void testAccessors() {
        assertEquals(id, event.eventId());
        assertEquals(at, event.occurredAt());
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000002"), event.taskId());
        assertEquals("scope-1", event.telescopeId());
    }

    @Test
    public void testOf() {
        ObservationStarted made = ObservationStarted.of(UUID.fromString("00000000-0000-0000-0000-000000000002"), "scope-1");
        assertNotNull(made.eventId());
        assertNotNull(made.occurredAt());
        assertNotEquals(ObservationStarted.of(UUID.fromString("00000000-0000-0000-0000-000000000002"), "scope-1").eventId(), made.eventId());
        assertEquals(new ObservationStarted(made.eventId(), made.occurredAt(), UUID.fromString("00000000-0000-0000-0000-000000000002"), "scope-1"), made);
    }

    @Test
    public void testEquals() {
        assertEquals(new ObservationStarted(id, at, UUID.fromString("00000000-0000-0000-0000-000000000002"), "scope-1"), event);
        assertNotEquals(new ObservationStarted(UUID.randomUUID(), at, UUID.fromString("00000000-0000-0000-0000-000000000002"), "scope-1"), event);
    }

    @Test
    public void testIsEvent() {
        Event asEvent = event;
        assertEquals(id, asEvent.eventId());
    }

    @Test
    public void testToString() {
        assertEquals("ObservationStarted[eventId=00000000-0000-0000-0000-000000000001, occurredAt=2026-12-10T00:00:00Z, taskId=00000000-0000-0000-0000-000000000002, telescopeId=scope-1]", event.toString());
    }
}
