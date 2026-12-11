package assessment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

public class AssessmentTest {

    Assessment assessment = new Assessment();

    @Test
    public void testConstructor() {
        assertNull(assessment.getObjectId());
        assertFalse(assessment.isHazardous());
    }

    @Test
    public void testObjectId() {
        assessment.setObjectId("3901001");
        assertEquals("3901001", assessment.getObjectId());
    }

    @Test
    public void testKind() {
        assessment.setKind("ASTEROID");
        assertEquals("ASTEROID", assessment.getKind());
    }

    @Test
    public void testName() {
        assessment.setName("(2026 XA1)");
        assertEquals("(2026 XA1)", assessment.getName());
    }

    @Test
    public void testApproachTime() {
        Instant when = Instant.parse("2026-12-11T06:42:00Z");
        assessment.setApproachTime(when);
        assertEquals(when, assessment.getApproachTime());
    }

    @Test
    public void testDiameterMeters() {
        assessment.setDiameterMeters(97.25);
        assertEquals(97.25, assessment.getDiameterMeters());
    }

    @Test
    public void testMissDistanceKm() {
        assessment.setMissDistanceKm(312455.1);
        assertEquals(312455.1, assessment.getMissDistanceKm());
    }

    @Test
    public void testVelocityKps() {
        assessment.setVelocityKps(14.2);
        assertEquals(14.2, assessment.getVelocityKps());
    }

    @Test
    public void testHazardous() {
        assessment.setHazardous(true);
        assertTrue(assessment.isHazardous());
    }

    @Test
    public void testImpactEnergyKt() {
        assessment.setImpactEnergyKt(2.1);
        assertEquals(2.1, assessment.getImpactEnergyKt());
    }

    @Test
    public void testLevel() {
        assessment.setLevel("HIGH");
        assertEquals("HIGH", assessment.getLevel());
    }

    @Test
    public void testRule() {
        assessment.setRule("ImpactCorridorRule");
        assertEquals("ImpactCorridorRule", assessment.getRule());
    }

    @Test
    public void testReason() {
        assessment.setReason("close");
        assertEquals("close", assessment.getReason());
    }

    @Test
    public void testAssessedAt() {
        Instant now = Instant.now();
        assessment.setAssessedAt(now);
        assertEquals(now, assessment.getAssessedAt());
    }
}
