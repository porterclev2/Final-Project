package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class NeoWsRangeTest {

    NeoWsRange dto = new NeoWsRange(60.1, 134.4);

    @Test
    public void testAccessors() {
        assertEquals(60.1, dto.estimatedDiameterMin());
        assertEquals(134.4, dto.estimatedDiameterMax());
    }

    @Test
    public void testEquals() {
        assertEquals(new NeoWsRange(60.1, 134.4), dto);
        assertNotEquals(new NeoWsRange(1.0, 134.4), dto);
    }

    @Test
    public void testToString() {
        assertEquals("NeoWsRange[estimatedDiameterMin=60.1, estimatedDiameterMax=134.4]", dto.toString());
    }
}
