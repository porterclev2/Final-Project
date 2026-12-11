package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import common.events.ObjectKind;
import common.events.ThreatLevel;

public class WatchRuleTest {

    WatchRule watchRule = new WatchRule();

    @Test
    public void testConstructor() {
        assertNull(watchRule.getId());
        assertNull(watchRule.getOwner());
        assertNull(watchRule.getMinLevel());
        assertNull(watchRule.getKind());
        assertNull(watchRule.getMaxMissDistanceKm());
    }

    @Test
    public void testId() {
        watchRule.setId(7L);
        assertEquals(7L, watchRule.getId());
    }

    @Test
    public void testOwner() {
        watchRule.setOwner("Jade");
        assertEquals("Jade", watchRule.getOwner());
    }

    @Test
    public void testMinLevel() {
        watchRule.setMinLevel(ThreatLevel.ELEVATED);
        assertEquals(ThreatLevel.ELEVATED, watchRule.getMinLevel());
    }

    @Test
    public void testKind() {
        watchRule.setKind(ObjectKind.ASTEROID);
        assertEquals(ObjectKind.ASTEROID, watchRule.getKind());
    }

    @Test
    public void testMaxMissDistanceKm() {
        watchRule.setMaxMissDistanceKm(1922000.0);
        assertEquals(1922000.0, watchRule.getMaxMissDistanceKm());
    }

    static ObjectView object(ObjectKind kind, ThreatLevel level, Double miss) {
        ObjectView object = new ObjectView();
        object.setKind(kind);
        object.setLevel(level);
        object.setMissDistanceKm(miss);
        return object;
    }

    @Test
    public void testMatchesLevelAtLeastMinimum() {
        watchRule.setMinLevel(ThreatLevel.ELEVATED);
        assertTrue(watchRule.matches(object(ObjectKind.ASTEROID, ThreatLevel.HIGH, 1.0)));
        assertTrue(watchRule.matches(object(ObjectKind.ASTEROID, ThreatLevel.ELEVATED, 1.0)));
        assertFalse(watchRule.matches(object(ObjectKind.ASTEROID, ThreatLevel.LOW, 1.0)));
    }

    @Test
    public void testMatchesKind() {
        watchRule.setMinLevel(ThreatLevel.NONE);
        watchRule.setKind(ObjectKind.FIREBALL);
        assertTrue(watchRule.matches(object(ObjectKind.FIREBALL, ThreatLevel.LOW, null)));
        assertFalse(watchRule.matches(object(ObjectKind.ASTEROID, ThreatLevel.LOW, 1.0)));
    }

    @Test
    public void testMatchesMaxMissDistance() {
        watchRule.setMinLevel(ThreatLevel.NONE);
        watchRule.setMaxMissDistanceKm(384400.0);
        assertTrue(watchRule.matches(object(ObjectKind.ASTEROID, ThreatLevel.HIGH, 384400.0)));
        assertFalse(watchRule.matches(object(ObjectKind.ASTEROID, ThreatLevel.HIGH, 384400.1)));
        assertFalse(watchRule.matches(object(ObjectKind.FIREBALL, ThreatLevel.HIGH, null)));
    }
}
