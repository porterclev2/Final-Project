package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class FeedPropertiesTest {

    FeedProperties dto = new FeedProperties("https://neows.test", "https://fireball.test", "KEY", true);

    @Test
    public void testAccessors() {
        assertEquals("https://neows.test", dto.neoWsUrl());
        assertEquals("https://fireball.test", dto.fireballUrl());
        assertEquals("KEY", dto.apiKey());
        assertEquals(true, dto.offline());
    }

    @Test
    public void testEquals() {
        assertEquals(new FeedProperties("https://neows.test", "https://fireball.test", "KEY", true), dto);
        assertNotEquals(new FeedProperties("other", "https://fireball.test", "KEY", true), dto);
    }

    @Test
    public void testToString() {
        assertEquals("FeedProperties[neoWsUrl=https://neows.test, fireballUrl=https://fireball.test, apiKey=KEY, offline=true]", dto.toString());
    }
}
