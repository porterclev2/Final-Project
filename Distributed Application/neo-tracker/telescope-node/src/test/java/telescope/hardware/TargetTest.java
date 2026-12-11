package telescope.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class TargetTest {

    Target target = new Target("(2026 XA1)", 120.0, 45.0);

    @Test
    public void testAccessors() {
        assertEquals("(2026 XA1)", target.name());
        assertEquals(120.0, target.azimuth());
        assertEquals(45.0, target.altitude());
    }

    @Test
    public void testEquals() {
        assertEquals(new Target("(2026 XA1)", 120.0, 45.0), target);
        assertNotEquals(new Target("(2026 XA1)", 121.0, 45.0), target);
    }

    @Test
    public void testToString() {
        assertEquals("Target[name=(2026 XA1), azimuth=120.0, altitude=45.0]", target.toString());
    }

    @Test
    public void testForNameIsStableAndAboveTheHorizon() {
        Target first = Target.forName("(2026 XA1)");
        assertEquals(first, Target.forName("(2026 XA1)"));
        assertEquals("(2026 XA1)", first.name());
        int hash = Math.abs("(2026 XA1)".hashCode());
        assertEquals(hash % 360, first.azimuth());
        assertEquals(20 + (hash / 360) % 70, first.altitude());
        assertTrue(first.altitude() >= 20 && first.altitude() < 90);
    }
}
