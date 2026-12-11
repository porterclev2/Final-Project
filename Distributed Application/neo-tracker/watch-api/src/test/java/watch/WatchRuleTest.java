package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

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
        watchRule.setMinLevel("ELEVATED");
        assertEquals("ELEVATED", watchRule.getMinLevel());
    }

    @Test
    public void testKind() {
        watchRule.setKind("ASTEROID");
        assertEquals("ASTEROID", watchRule.getKind());
    }

    @Test
    public void testMaxMissDistanceKm() {
        watchRule.setMaxMissDistanceKm(1922000.0);
        assertEquals(1922000.0, watchRule.getMaxMissDistanceKm());
    }
}
