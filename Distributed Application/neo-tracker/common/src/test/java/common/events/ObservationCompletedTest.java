package common.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

public class ObservationCompletedTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    Instant at = Instant.parse("2026-12-10T00:00:00Z");
    ObservationCompleted event = new ObservationCompleted(id, at, UUID.fromString("00000000-0000-0000-0000-000000000002"), "scope-1", 5, true, "done");

    @Test
    public void testAccessors() {
        assertEquals(id, event.eventId());
        assertEquals(at, event.occurredAt());
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000002"), event.taskId());
        assertEquals("scope-1", event.telescopeId());
        assertEquals(5, event.exposuresTaken());
        assertEquals(true, event.success());
        assertEquals("done", event.message());
    }

    @Test
    public void testOf() {
        ObservationCompleted made = ObservationCompleted.of(UUID.fromString("00000000-0000-0000-0000-000000000002"), "scope-1", 5, true, "done");
        assertNotNull(made.eventId());
        assertNotNull(made.occurredAt());
        assertNotEquals(ObservationCompleted.of(UUID.fromString("00000000-0000-0000-0000-000000000002"), "scope-1", 5, true, "done").eventId(), made.eventId());
        assertEquals(new ObservationCompleted(made.eventId(), made.occurredAt(), UUID.fromString("00000000-0000-0000-0000-000000000002"), "scope-1", 5, true, "done"), made);
    }

    @Test
    public void testEquals() {
        assertEquals(new ObservationCompleted(id, at, UUID.fromString("00000000-0000-0000-0000-000000000002"), "scope-1", 5, true, "done"), event);
        assertNotEquals(new ObservationCompleted(UUID.randomUUID(), at, UUID.fromString("00000000-0000-0000-0000-000000000002"), "scope-1", 5, true, "done"), event);
    }

    @Test
    public void testIsEvent() {
        Event asEvent = event;
        assertEquals(id, asEvent.eventId());
    }

    @Test
    public void testToString() {
        assertEquals("ObservationCompleted[eventId=00000000-0000-0000-0000-000000000001, occurredAt=2026-12-10T00:00:00Z, taskId=00000000-0000-0000-0000-000000000002, telescopeId=scope-1, exposuresTaken=5, success=true, message=done]", event.toString());
    }
}
