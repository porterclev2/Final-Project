package ingest.client;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.util.Map;

import org.junit.jupiter.api.Test;

public class OfflineFeedClientTest {

    OfflineFeedClient client = new OfflineFeedClient(Map.of("https://neows.test/feed", "offline/neows-feed.json",
            "https://fireball.test/fireball.api", "offline/fireballs.json", "https://missing.test", "offline/missing.json"));

    @Test
    public void testConstructor() {
        assertNotNull(new OfflineFeedClient(Map.of()));
    }

    @Test
    public void testGetReadsTheResourceForTheBaseUrl() {
        assertTrue(client.get(URI.create("https://neows.test/feed?start_date=2026-12-10&api_key=KEY")).contains("near_earth_objects"));
        assertTrue(client.get(URI.create("https://fireball.test/fireball.api?date-min=2026-12-05")).contains("\"fields\""));
    }

    @Test
    public void testUnknownUrlFails() {
        assertThrows(FeedUnavailableException.class, () -> client.get(URI.create("https://other.test/feed")));
    }

    @Test
    public void testMissingResourceFails() {
        assertThrows(FeedUnavailableException.class, () -> client.get(URI.create("https://missing.test/feed")));
    }
}
