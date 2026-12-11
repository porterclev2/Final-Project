package assessment.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import common.events.ThreatLevel;

public class DistantObjectRuleTest {

    DistantObjectRule rule = new DistantObjectRule();

    @Test
    public void testAppliesFartherThanPointZeroFiveAu() {
        assertTrue(rule.applies(TestObjects.asteroid(49.15, 7479895.0, false)));
    }

    @Test
    public void testDoesNotApplyCloserOrUnknown() {
        assertFalse(rule.applies(TestObjects.asteroid(49.15, 7479894.0, false)));
        assertFalse(rule.applies(TestObjects.asteroid(49.15, null, false)));
    }

    @Test
    public void testVerdictIsNone() {
        assertEquals(new Verdict(ThreatLevel.NONE, "DistantObjectRule", "Passes 41000000 km away, farther than 0.05 AU"),
                rule.verdict(TestObjects.asteroid(49.15, 41000000.0, false)));
    }
}
