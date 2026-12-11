package assessment.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import common.events.ThreatLevel;

public class DefaultRuleTest {

    DefaultRule rule = new DefaultRule();

    @Test
    public void testAlwaysApplies() {
        assertTrue(rule.applies(TestObjects.asteroid(null, null, false)));
        assertTrue(rule.applies(TestObjects.fireball(null)));
    }

    @Test
    public void testVerdictIsLow() {
        assertEquals(new Verdict(ThreatLevel.LOW, "DefaultRule", "No other rule applies"), rule.verdict(TestObjects.asteroid(13.15, 3800000.0, false)));
    }
}
