package assessment.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

import common.events.ThreatLevel;

public class VerdictTest {

    Verdict verdict = new Verdict(ThreatLevel.HIGH, "ImpactCorridorRule", "Too close");

    @Test
    public void testAccessors() {
        assertEquals(ThreatLevel.HIGH, verdict.level());
        assertEquals("ImpactCorridorRule", verdict.rule());
        assertEquals("Too close", verdict.reason());
    }

    @Test
    public void testEquals() {
        assertEquals(new Verdict(ThreatLevel.HIGH, "ImpactCorridorRule", "Too close"), verdict);
        assertNotEquals(new Verdict(ThreatLevel.LOW, "ImpactCorridorRule", "Too close"), verdict);
    }

    @Test
    public void testToString() {
        assertEquals("Verdict[level=HIGH, rule=ImpactCorridorRule, reason=Too close]", verdict.toString());
    }
}
