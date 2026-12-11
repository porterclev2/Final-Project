package common.events;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ThreatLevelTest {

    @Test
    public void testValues() {
        assertArrayEquals(new ThreatLevel[] {ThreatLevel.NONE, ThreatLevel.LOW, ThreatLevel.ELEVATED, ThreatLevel.HIGH},
                ThreatLevel.values());
    }

    @Test
    public void testValueOf() {
        assertEquals(ThreatLevel.HIGH, ThreatLevel.valueOf("HIGH"));
        assertThrows(IllegalArgumentException.class, () -> ThreatLevel.valueOf("SEVERE"));
    }

    @Test
    public void testIsAtLeast() {
        assertTrue(ThreatLevel.HIGH.isAtLeast(ThreatLevel.ELEVATED));
        assertTrue(ThreatLevel.ELEVATED.isAtLeast(ThreatLevel.ELEVATED));
        assertFalse(ThreatLevel.LOW.isAtLeast(ThreatLevel.ELEVATED));
        assertTrue(ThreatLevel.NONE.isAtLeast(ThreatLevel.NONE));
    }
}
