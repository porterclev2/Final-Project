package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

public class NeoWsObjectTest {

    NeoWsObject dto = new NeoWsObject("3901001", "(2026 XA1)", true, null, List.of());

    @Test
    public void testAccessors() {
        assertEquals("3901001", dto.id());
        assertEquals("(2026 XA1)", dto.name());
        assertEquals(true, dto.isPotentiallyHazardousAsteroid());
        assertEquals(null, dto.estimatedDiameter());
        assertEquals(List.of(), dto.closeApproachData());
    }

    @Test
    public void testEquals() {
        assertEquals(new NeoWsObject("3901001", "(2026 XA1)", true, null, List.of()), dto);
        assertNotEquals(new NeoWsObject("other", "(2026 XA1)", true, null, List.of()), dto);
    }

    @Test
    public void testToString() {
        assertEquals("NeoWsObject[id=3901001, name=(2026 XA1), isPotentiallyHazardousAsteroid=true, estimatedDiameter=null, closeApproachData=[]]", dto.toString());
    }
}
