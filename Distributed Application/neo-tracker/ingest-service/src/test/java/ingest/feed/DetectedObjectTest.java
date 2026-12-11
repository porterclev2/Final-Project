package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import common.events.ObjectDetected;
import common.events.ObjectKind;

public class DetectedObjectTest {

    Instant when = Instant.parse("2026-12-11T06:42:00Z");
    DetectedObject object = new DetectedObject("3901001", ObjectKind.ASTEROID, "(2026 XA1)", when, 97.25, 312455.1, 14.2, false, null);

    @Test
    public void testAccessors() {
        assertEquals("3901001", object.objectId());
        assertEquals(ObjectKind.ASTEROID, object.kind());
        assertEquals("(2026 XA1)", object.name());
        assertEquals(when, object.approachTime());
        assertEquals(97.25, object.diameterMeters());
        assertEquals(312455.1, object.missDistanceKm());
        assertEquals(14.2, object.velocityKps());
        assertEquals(false, object.hazardous());
        assertEquals(null, object.impactEnergyKt());
    }

    @Test
    public void testEquals() {
        assertEquals(new DetectedObject("3901001", ObjectKind.ASTEROID, "(2026 XA1)", when, 97.25, 312455.1, 14.2, false, null), object);
        assertNotEquals(new DetectedObject("3901002", ObjectKind.ASTEROID, "(2026 XA1)", when, 97.25, 312455.1, 14.2, false, null), object);
    }

    @Test
    public void testToString() {
        assertEquals("DetectedObject[objectId=3901001, kind=ASTEROID, name=(2026 XA1), approachTime=2026-12-11T06:42:00Z, "
                + "diameterMeters=97.25, missDistanceKm=312455.1, velocityKps=14.2, hazardous=false, impactEnergyKt=null]", object.toString());
    }

    @Test
    public void testToEvent() {
        ObjectDetected event = object.toEvent();
        assertEquals(new ObjectDetected(event.eventId(), event.occurredAt(), "3901001", ObjectKind.ASTEROID, "(2026 XA1)", when, 97.25,
                312455.1, 14.2, false, null), event);
    }
}
