package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class WatchRuleRequestTest {

    WatchRuleRequest dto = new WatchRuleRequest("Jade", "ELEVATED", "ASTEROID", 1922000.0);

    @Test
    public void testAccessors() {
        assertEquals("Jade", dto.owner());
        assertEquals("ELEVATED", dto.minLevel());
        assertEquals("ASTEROID", dto.kind());
        assertEquals(1922000.0, dto.maxMissDistanceKm());
    }

    @Test
    public void testEquals() {
        assertEquals(new WatchRuleRequest("Jade", "ELEVATED", "ASTEROID", 1922000.0), dto);
        assertNotEquals(new WatchRuleRequest("Kyle", "ELEVATED", "ASTEROID", 1922000.0), dto);
    }

    @Test
    public void testToString() {
        assertEquals("WatchRuleRequest[owner=Jade, minLevel=ELEVATED, kind=ASTEROID, maxMissDistanceKm=1922000.0]", dto.toString());
    }
}
