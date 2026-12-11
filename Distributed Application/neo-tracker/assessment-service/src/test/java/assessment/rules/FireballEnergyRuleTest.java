package assessment.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import common.events.ThreatLevel;

public class FireballEnergyRuleTest {

    FireballEnergyRule rule = new FireballEnergyRule();

    @Test
    public void testAppliesOnlyToFireballs() {
        assertTrue(rule.applies(TestObjects.fireball(null)));
        assertFalse(rule.applies(TestObjects.asteroid(97.25, 312455.1, true)));
    }

    @Test
    public void testAtLeastOneKilotonIsElevated() {
        assertEquals(new Verdict(ThreatLevel.ELEVATED, "FireballEnergyRule", "Impact energy of 1.0 kt is at least 1 kt"),
                rule.verdict(TestObjects.fireball(1.0)));
    }

    @Test
    public void testBelowOneKilotonIsLow() {
        assertEquals(new Verdict(ThreatLevel.LOW, "FireballEnergyRule", "Impact energy of 0.3 kt is below 1 kt"),
                rule.verdict(TestObjects.fireball(0.3)));
    }

    @Test
    public void testNoEnergyIsLow() {
        assertEquals(new Verdict(ThreatLevel.LOW, "FireballEnergyRule", "No impact energy was reported"),
                rule.verdict(TestObjects.fireball(null)));
    }
}
