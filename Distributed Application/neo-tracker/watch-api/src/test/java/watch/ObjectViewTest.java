package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import common.events.ObjectKind;
import common.events.ThreatLevel;

public class ObjectViewTest {

    ObjectView objectView = new ObjectView();

    @Test
    public void testConstructor() {
        assertNull(objectView.getObjectId());
        assertNull(objectView.getKind());
        assertNull(objectView.getName());
        assertNull(objectView.getApproachTime());
        assertNull(objectView.getDiameterMeters());
        assertNull(objectView.getMissDistanceKm());
        assertNull(objectView.getLevel());
        assertNull(objectView.getRule());
        assertNull(objectView.getReason());
        assertNull(objectView.getUpdatedAt());
    }

    @Test
    public void testObjectId() {
        objectView.setObjectId("3901001");
        assertEquals("3901001", objectView.getObjectId());
    }

    @Test
    public void testKind() {
        objectView.setKind(ObjectKind.ASTEROID);
        assertEquals(ObjectKind.ASTEROID, objectView.getKind());
    }

    @Test
    public void testName() {
        objectView.setName("(2026 XA1)");
        assertEquals("(2026 XA1)", objectView.getName());
    }

    @Test
    public void testApproachTime() {
        objectView.setApproachTime(Instant.parse("2026-12-11T06:42:00Z"));
        assertEquals(Instant.parse("2026-12-11T06:42:00Z"), objectView.getApproachTime());
    }

    @Test
    public void testDiameterMeters() {
        objectView.setDiameterMeters(97.25);
        assertEquals(97.25, objectView.getDiameterMeters());
    }

    @Test
    public void testMissDistanceKm() {
        objectView.setMissDistanceKm(312455.1);
        assertEquals(312455.1, objectView.getMissDistanceKm());
    }

    @Test
    public void testLevel() {
        objectView.setLevel(ThreatLevel.HIGH);
        assertEquals(ThreatLevel.HIGH, objectView.getLevel());
    }

    @Test
    public void testRule() {
        objectView.setRule("ImpactCorridorRule");
        assertEquals("ImpactCorridorRule", objectView.getRule());
    }

    @Test
    public void testReason() {
        objectView.setReason("Passes 312455 km away");
        assertEquals("Passes 312455 km away", objectView.getReason());
    }

    @Test
    public void testUpdatedAt() {
        objectView.setUpdatedAt(Instant.parse("2026-12-11T06:42:00Z"));
        assertEquals(Instant.parse("2026-12-11T06:42:00Z"), objectView.getUpdatedAt());
    }
}
