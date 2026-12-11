package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class NeoWsApproachTest {

    NeoWsApproach dto = new NeoWsApproach(1797000000000L, new NeoWsVelocity("14.2"), new NeoWsDistance("312455.1"));

    @Test
    public void testAccessors() {
        assertEquals(1797000000000L, dto.epochDateCloseApproach());
        assertEquals(new NeoWsVelocity("14.2"), dto.relativeVelocity());
        assertEquals(new NeoWsDistance("312455.1"), dto.missDistance());
    }

    @Test
    public void testEquals() {
        assertEquals(new NeoWsApproach(1797000000000L, new NeoWsVelocity("14.2"), new NeoWsDistance("312455.1")), dto);
        assertNotEquals(new NeoWsApproach(1L, new NeoWsVelocity("14.2"), new NeoWsDistance("312455.1")), dto);
    }

    @Test
    public void testToString() {
        assertEquals("NeoWsApproach[epochDateCloseApproach=1797000000000, relativeVelocity=NeoWsVelocity[kilometersPerSecond=14.2], missDistance=NeoWsDistance[kilometers=312455.1]]", dto.toString());
    }
}
