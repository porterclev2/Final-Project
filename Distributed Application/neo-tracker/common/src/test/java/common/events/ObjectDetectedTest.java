package common.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

public class ObjectDetectedTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    Instant at = Instant.parse("2026-12-10T00:00:00Z");
    ObjectDetected event = new ObjectDetected(id, at, "3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.parse("2026-12-11T06:42:00Z"), 97.25, 97.25, 97.25, true, 97.25);

    @Test
    public void testAccessors() {
        assertEquals(id, event.eventId());
        assertEquals(at, event.occurredAt());
        assertEquals("3901001", event.objectId());
        assertEquals(ObjectKind.ASTEROID, event.kind());
        assertEquals("(2026 XA1)", event.name());
        assertEquals(Instant.parse("2026-12-11T06:42:00Z"), event.approachTime());
        assertEquals(97.25, event.diameterMeters());
        assertEquals(97.25, event.missDistanceKm());
        assertEquals(97.25, event.velocityKps());
        assertEquals(true, event.hazardous());
        assertEquals(97.25, event.impactEnergyKt());
    }

    @Test
    public void testOf() {
        ObjectDetected made = ObjectDetected.of("3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.parse("2026-12-11T06:42:00Z"), 97.25, 97.25, 97.25, true, 97.25);
        assertNotNull(made.eventId());
        assertNotNull(made.occurredAt());
        assertNotEquals(ObjectDetected.of("3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.parse("2026-12-11T06:42:00Z"), 97.25, 97.25, 97.25, true, 97.25).eventId(), made.eventId());
        assertEquals(new ObjectDetected(made.eventId(), made.occurredAt(), "3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.parse("2026-12-11T06:42:00Z"), 97.25, 97.25, 97.25, true, 97.25), made);
    }

    @Test
    public void testEquals() {
        assertEquals(new ObjectDetected(id, at, "3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.parse("2026-12-11T06:42:00Z"), 97.25, 97.25, 97.25, true, 97.25), event);
        assertNotEquals(new ObjectDetected(UUID.randomUUID(), at, "3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.parse("2026-12-11T06:42:00Z"), 97.25, 97.25, 97.25, true, 97.25), event);
    }

    @Test
    public void testIsEvent() {
        Event asEvent = event;
        assertEquals(id, asEvent.eventId());
    }

    @Test
    public void testToString() {
        assertEquals("ObjectDetected[eventId=00000000-0000-0000-0000-000000000001, occurredAt=2026-12-10T00:00:00Z, objectId=3901001, kind=ASTEROID, name=(2026 XA1), approachTime=2026-12-11T06:42:00Z, diameterMeters=97.25, missDistanceKm=97.25, velocityKps=97.25, hazardous=true, impactEnergyKt=97.25]", event.toString());
    }
}
