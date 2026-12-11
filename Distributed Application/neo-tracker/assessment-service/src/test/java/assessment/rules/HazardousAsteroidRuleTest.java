package assessment.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import common.events.ThreatLevel;

public class HazardousAsteroidRuleTest {

    HazardousAsteroidRule rule = new HazardousAsteroidRule();

    @Test
    public void testAppliesOnlyToHazardousObjects() {
        assertTrue(rule.applies(TestObjects.asteroid(291.0, 5600000.0, true)));
        assertFalse(rule.applies(TestObjects.asteroid(291.0, 5600000.0, false)));
    }

    @Test
    public void testVerdictIsElevated() {
        assertEquals(new Verdict(ThreatLevel.ELEVATED, "HazardousAsteroidRule", "NASA flags it as a potentially hazardous asteroid"),
                rule.verdict(TestObjects.asteroid(291.0, 5600000.0, true)));
    }
}
