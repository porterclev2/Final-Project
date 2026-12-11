package assessment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

public class DetectedObjectDtoTest {

    Instant when = Instant.parse("2026-12-11T06:42:00Z");
    DetectedObjectDto dto = new DetectedObjectDto("3901001", "ASTEROID", "(2026 XA1)", when, 97.25, 312455.1, 14.2, true, null);

    @Test
    public void testAccessors() {
        assertEquals("3901001", dto.objectId());
        assertEquals("ASTEROID", dto.kind());
        assertEquals("(2026 XA1)", dto.name());
        assertEquals(when, dto.approachTime());
        assertEquals(97.25, dto.diameterMeters());
        assertEquals(312455.1, dto.missDistanceKm());
        assertEquals(14.2, dto.velocityKps());
        assertTrue(dto.hazardous());
        assertNull(dto.impactEnergyKt());
    }

    @Test
    public void testEquals() {
        assertEquals(new DetectedObjectDto("3901001", "ASTEROID", "(2026 XA1)", when, 97.25, 312455.1, 14.2, true, null), dto);
        assertNotEquals(new DetectedObjectDto("3901001", "FIREBALL", "(2026 XA1)", when, 97.25, 312455.1, 14.2, true, null), dto);
    }

    @Test
    public void testToString() {
        assertEquals("DetectedObjectDto[objectId=3901001, kind=ASTEROID, name=(2026 XA1), approachTime=2026-12-11T06:42:00Z, "
                + "diameterMeters=97.25, missDistanceKm=312455.1, velocityKps=14.2, hazardous=true, impactEnergyKt=null]", dto.toString());
    }
}
