package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.Duration;

import org.junit.jupiter.api.Test;

public class FeedPropertiesTest {

    FeedProperties dto = new FeedProperties("https://neows.test", "https://fireball.test", "KEY", true, Duration.ofMinutes(10), 25);

    @Test
    public void testAccessors() {
        assertEquals("https://neows.test", dto.neoWsUrl());
        assertEquals("https://fireball.test", dto.fireballUrl());
        assertEquals("KEY", dto.apiKey());
        assertEquals(true, dto.offline());
        assertEquals(Duration.ofMinutes(10), dto.cacheTtl());
        assertEquals(25, dto.hourlyLimit());
    }

    @Test
    public void testEquals() {
        assertEquals(new FeedProperties("https://neows.test", "https://fireball.test", "KEY", true, Duration.ofMinutes(10), 25), dto);
        assertNotEquals(new FeedProperties("https://neows.test", "https://fireball.test", "KEY", true, Duration.ofMinutes(10), 30), dto);
    }

    @Test
    public void testToString() {
        assertEquals("FeedProperties[neoWsUrl=https://neows.test, fireballUrl=https://fireball.test, apiKey=KEY, offline=true, cacheTtl=PT10M, hourlyLimit=25]", dto.toString());
    }
}
