package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class NeoWsVelocityTest {

    NeoWsVelocity dto = new NeoWsVelocity("14.2");

    @Test
    public void testAccessors() {
        assertEquals("14.2", dto.kilometersPerSecond());
    }

    @Test
    public void testEquals() {
        assertEquals(new NeoWsVelocity("14.2"), dto);
        assertNotEquals(new NeoWsVelocity("other"), dto);
    }

    @Test
    public void testToString() {
        assertEquals("NeoWsVelocity[kilometersPerSecond=14.2]", dto.toString());
    }
}
