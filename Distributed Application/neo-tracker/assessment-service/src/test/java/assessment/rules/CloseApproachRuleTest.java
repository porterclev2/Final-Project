package assessment.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import common.events.ThreatLevel;

public class CloseApproachRuleTest {

    CloseApproachRule rule = new CloseApproachRule();

    @Test
    public void testAppliesInsideFiveLunarDistances() {
        assertTrue(rule.applies(TestObjects.asteroid(19.9, 1921999.0, false)));
    }

    @Test
    public void testDoesNotApplyFartherOrUnknown() {
        assertFalse(rule.applies(TestObjects.asteroid(19.9, 1922000.0, false)));
        assertFalse(rule.applies(TestObjects.asteroid(19.9, null, false)));
    }

    @Test
    public void testVerdictIsElevated() {
        assertEquals(new Verdict(ThreatLevel.ELEVATED, "CloseApproachRule", "Passes 1250000 km away, inside 5 lunar distances"),
                rule.verdict(TestObjects.asteroid(19.9, 1250000.0, false)));
    }
}
