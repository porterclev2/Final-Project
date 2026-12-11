package assessment.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import common.events.ThreatLevel;

public class ImpactCorridorRuleTest {

    ImpactCorridorRule rule = new ImpactCorridorRule();

    @Test
    public void testAppliesToLargeObjectsInsideOneLunarDistance() {
        assertTrue(rule.applies(TestObjects.asteroid(50.0, 384399.0, false)));
    }

    @Test
    public void testDoesNotApplyToSmallFarOrUnknownObjects() {
        assertFalse(rule.applies(TestObjects.asteroid(49.9, 312455.1, false)));
        assertFalse(rule.applies(TestObjects.asteroid(97.25, 384400.0, false)));
        assertFalse(rule.applies(TestObjects.asteroid(null, 312455.1, false)));
        assertFalse(rule.applies(TestObjects.asteroid(97.25, null, false)));
    }

    @Test
    public void testVerdictIsHigh() {
        assertEquals(new Verdict(ThreatLevel.HIGH, "ImpactCorridorRule", "Passes 312455 km away, inside 1 lunar distance, and is 97 m wide"),
                rule.verdict(TestObjects.asteroid(97.25, 312455.1, false)));
    }
}
