package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class NeoWsDistanceTest {

    NeoWsDistance dto = new NeoWsDistance("312455.1");

    @Test
    public void testAccessors() {
        assertEquals("312455.1", dto.kilometers());
    }

    @Test
    public void testEquals() {
        assertEquals(new NeoWsDistance("312455.1"), dto);
        assertNotEquals(new NeoWsDistance("other"), dto);
    }

    @Test
    public void testToString() {
        assertEquals("NeoWsDistance[kilometers=312455.1]", dto.toString());
    }
}
