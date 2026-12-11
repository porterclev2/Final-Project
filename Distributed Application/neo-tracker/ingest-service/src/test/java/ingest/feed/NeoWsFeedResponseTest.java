package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

public class NeoWsFeedResponseTest {

    NeoWsFeedResponse dto = new NeoWsFeedResponse(Map.of("2026-12-10", List.of()));

    @Test
    public void testAccessors() {
        assertEquals(Map.of("2026-12-10", List.of()), dto.nearEarthObjects());
    }

    @Test
    public void testEquals() {
        assertEquals(new NeoWsFeedResponse(Map.of("2026-12-10", List.of())), dto);
        assertNotEquals(new NeoWsFeedResponse(null), dto);
    }

    @Test
    public void testToString() {
        assertEquals("NeoWsFeedResponse[nearEarthObjects={2026-12-10=[]}]", dto.toString());
    }
}
