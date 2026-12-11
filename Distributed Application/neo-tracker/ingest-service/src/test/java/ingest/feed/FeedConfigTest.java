package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.RestTemplate;

public class FeedConfigTest {

    FeedConfig config = new FeedConfig();
    RestTemplate rest = mock(RestTemplate.class);
    FeedProperties properties = new FeedProperties("https://neows.test", "https://fireball.test", "KEY", true);

    @Test
    public void testRestTemplate() {
        RestTemplateBuilder builder = mock(RestTemplateBuilder.class);
        when(builder.build()).thenReturn(rest);
        assertSame(rest, config.restTemplate(builder));
    }

    @Test
    public void testNeoWsFeed() {
        DetectionFeed feed = config.neoWsFeed(rest, properties);
        assertInstanceOf(NeoWsFeedAdapter.class, feed);
        assertEquals(5, feed.detect(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10)).size());
    }

    @Test
    public void testFireballFeed() {
        DetectionFeed feed = config.fireballFeed(rest, properties);
        assertInstanceOf(FireballFeedAdapter.class, feed);
        assertEquals("Fireball", feed.name());
    }
}
