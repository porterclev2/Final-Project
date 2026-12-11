package common.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

public class ObservationTaskTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    Instant at = Instant.parse("2026-12-10T00:00:00Z");
    ObservationTask event = new ObservationTask(id, at, UUID.fromString("00000000-0000-0000-0000-000000000002"), "3901001", "(2026 XA1)", 5, 5, 20.0);

    @Test
    public void testAccessors() {
        assertEquals(id, event.eventId());
        assertEquals(at, event.occurredAt());
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000002"), event.taskId());
        assertEquals("3901001", event.objectId());
        assertEquals("(2026 XA1)", event.targetName());
        assertEquals(5, event.priority());
        assertEquals(5, event.exposures());
        assertEquals(20.0, event.exposureSeconds());
    }

    @Test
    public void testOf() {
        ObservationTask made = ObservationTask.of(UUID.fromString("00000000-0000-0000-0000-000000000002"), "3901001", "(2026 XA1)", 5, 5, 20.0);
        assertNotNull(made.eventId());
        assertNotNull(made.occurredAt());
        assertNotEquals(ObservationTask.of(UUID.fromString("00000000-0000-0000-0000-000000000002"), "3901001", "(2026 XA1)", 5, 5, 20.0).eventId(), made.eventId());
        assertEquals(new ObservationTask(made.eventId(), made.occurredAt(), UUID.fromString("00000000-0000-0000-0000-000000000002"), "3901001", "(2026 XA1)", 5, 5, 20.0), made);
    }

    @Test
    public void testEquals() {
        assertEquals(new ObservationTask(id, at, UUID.fromString("00000000-0000-0000-0000-000000000002"), "3901001", "(2026 XA1)", 5, 5, 20.0), event);
        assertNotEquals(new ObservationTask(UUID.randomUUID(), at, UUID.fromString("00000000-0000-0000-0000-000000000002"), "3901001", "(2026 XA1)", 5, 5, 20.0), event);
    }

    @Test
    public void testIsEvent() {
        Event asEvent = event;
        assertEquals(id, asEvent.eventId());
    }

    @Test
    public void testToString() {
        assertEquals("ObservationTask[eventId=00000000-0000-0000-0000-000000000001, occurredAt=2026-12-10T00:00:00Z, taskId=00000000-0000-0000-0000-000000000002, objectId=3901001, targetName=(2026 XA1), priority=5, exposures=5, exposureSeconds=20.0]", event.toString());
    }
}
