package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import ingest.client.CachingFeedClient;
import ingest.client.FeedClient;
import ingest.client.RateLimitExceededException;

public class FeedConfigTest {

    FeedConfig config = new FeedConfig();
    FeedProperties offline = new FeedProperties("https://neows.test/feed", "https://fireball.test/fireball.api", "KEY", true,
            Duration.ofMinutes(10), 1);
    FeedProperties online = new FeedProperties("https://neows.test/feed", "https://fireball.test/fireball.api", "KEY", false,
            Duration.ofMinutes(10), 25);

    @Test
    public void testOfflineFeedClientServesRecordedResponsesBehindTheProxy() {
        FeedClient client = config.feedClient(offline);
        assertInstanceOf(CachingFeedClient.class, client);
        String body = client.get(URI.create("https://fireball.test/fireball.api?date-min=2026-12-05&date-max=2026-12-12"));
        assertEquals(true, body.contains("\"fields\""));
        assertThrows(RateLimitExceededException.class, () -> client.get(URI.create("https://neows.test/feed?start_date=2026-12-10")));
    }

    @Test
    public void testOnlineFeedClientIsTheProxy() {
        assertInstanceOf(CachingFeedClient.class, config.feedClient(online));
    }

    @Test
    public void testNeoWsFeed() {
        DetectionFeed feed = config.neoWsFeed(config.feedClient(offline), offline);
        assertInstanceOf(NeoWsFeedAdapter.class, feed);
        assertEquals(5, feed.detect(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10)).size());
    }

    @Test
    public void testFireballFeed() {
        DetectionFeed feed = config.fireballFeed(config.feedClient(offline), offline);
        assertInstanceOf(FireballFeedAdapter.class, feed);
        assertEquals(2, feed.detect(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 12)).size());
    }
}
