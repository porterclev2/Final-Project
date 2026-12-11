package ingest.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.Instant;

import org.junit.jupiter.api.Test;

public class CachedResponseTest {

    Instant when = Instant.parse("2026-12-10T12:00:00Z");
    CachedResponse response = new CachedResponse("{}", when);

    @Test
    public void testAccessors() {
        assertEquals("{}", response.body());
        assertEquals(when, response.fetchedAt());
    }

    @Test
    public void testEquals() {
        assertEquals(new CachedResponse("{}", when), response);
        assertNotEquals(new CachedResponse("[]", when), response);
    }

    @Test
    public void testToString() {
        assertEquals("CachedResponse[body={}, fetchedAt=2026-12-10T12:00:00Z]", response.toString());
    }
}
