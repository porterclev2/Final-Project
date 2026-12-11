package assessment.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import common.events.ObjectDetected;

public class ThreatRulesTest {

    ThreatRule chain = ThreatRules.standardChain();

    String decidedBy(ObjectDetected object) {
        return chain.evaluate(object).rule();
    }

    @Test
    public void testConstructor() {
        assertNotNull(new ThreatRules());
    }

    @Test
    public void testChainStartsWithTheFireballRule() {
        assertInstanceOf(FireballEnergyRule.class, chain);
        assertEquals("FireballEnergyRule", decidedBy(TestObjects.fireball(null)));
    }

    @Test
    public void testImpactCorridorComesBeforeHazardous() {
        assertEquals("ImpactCorridorRule", decidedBy(TestObjects.asteroid(97.25, 312455.1, true)));
    }

    @Test
    public void testHazardousComesBeforeDistance() {
        assertEquals("HazardousAsteroidRule", decidedBy(TestObjects.asteroid(291.0, 41000000.0, true)));
        assertEquals("HazardousAsteroidRule", decidedBy(TestObjects.asteroid(20.0, 312455.1, true)));
    }

    @Test
    public void testSmallCloseObjectFallsToCloseApproach() {
        assertEquals("CloseApproachRule", decidedBy(TestObjects.asteroid(20.0, 312455.1, false)));
    }

    @Test
    public void testDistantObject() {
        assertEquals("DistantObjectRule", decidedBy(TestObjects.asteroid(49.15, 41000000.0, false)));
    }

    @Test
    public void testEverythingElseFallsToDefault() {
        assertEquals("DefaultRule", decidedBy(TestObjects.asteroid(13.15, 3800000.0, false)));
        assertEquals("DefaultRule", decidedBy(TestObjects.asteroid(null, null, false)));
    }
}
