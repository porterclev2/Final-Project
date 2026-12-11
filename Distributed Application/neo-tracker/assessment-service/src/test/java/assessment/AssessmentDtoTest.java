package assessment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.Instant;

import org.junit.jupiter.api.Test;

public class AssessmentDtoTest {

    Instant when = Instant.parse("2026-12-11T06:42:00Z");
    AssessmentDto dto = new AssessmentDto("3901001", "ASTEROID", "(2026 XA1)", when, 97.25, 312455.1, "HIGH", "ImpactCorridorRule", "close");

    @Test
    public void testAccessors() {
        assertEquals("3901001", dto.objectId());
        assertEquals("ASTEROID", dto.kind());
        assertEquals("(2026 XA1)", dto.name());
        assertEquals(when, dto.approachTime());
        assertEquals(97.25, dto.diameterMeters());
        assertEquals(312455.1, dto.missDistanceKm());
        assertEquals("HIGH", dto.level());
        assertEquals("ImpactCorridorRule", dto.rule());
        assertEquals("close", dto.reason());
    }

    @Test
    public void testEquals() {
        assertEquals(new AssessmentDto("3901001", "ASTEROID", "(2026 XA1)", when, 97.25, 312455.1, "HIGH", "ImpactCorridorRule", "close"), dto);
        assertNotEquals(new AssessmentDto("3901001", "ASTEROID", "(2026 XA1)", when, 97.25, 312455.1, "LOW", "DefaultRule", "close"), dto);
    }

    @Test
    public void testToString() {
        assertEquals("AssessmentDto[objectId=3901001, kind=ASTEROID, name=(2026 XA1), approachTime=2026-12-11T06:42:00Z, "
                + "diameterMeters=97.25, missDistanceKm=312455.1, level=HIGH, rule=ImpactCorridorRule, reason=close]", dto.toString());
    }
}
