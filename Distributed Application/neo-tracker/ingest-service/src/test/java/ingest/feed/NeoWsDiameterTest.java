package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class NeoWsDiameterTest {

    NeoWsDiameter dto = new NeoWsDiameter(new NeoWsRange(60.1, 134.4));

    @Test
    public void testAccessors() {
        assertEquals(new NeoWsRange(60.1, 134.4), dto.meters());
    }

    @Test
    public void testEquals() {
        assertEquals(new NeoWsDiameter(new NeoWsRange(60.1, 134.4)), dto);
        assertNotEquals(new NeoWsDiameter(null), dto);
    }

    @Test
    public void testToString() {
        assertEquals("NeoWsDiameter[meters=NeoWsRange[estimatedDiameterMin=60.1, estimatedDiameterMax=134.4]]", dto.toString());
    }
}
