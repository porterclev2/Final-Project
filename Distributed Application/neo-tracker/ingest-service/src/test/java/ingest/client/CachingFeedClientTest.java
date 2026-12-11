package ingest.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

public class CachingFeedClientTest {

    static final URI FEED = URI.create("https://neows.test/feed?start_date=2026-12-10");
    static final URI OTHER = URI.create("https://neows.test/feed?start_date=2026-12-18");
    static final Instant NOW = Instant.parse("2026-12-10T12:00:00Z");

    FeedClient delegate = mock(FeedClient.class);
    Clock clock = mock(Clock.class);
    CachingFeedClient client = new CachingFeedClient(delegate, Duration.ofMinutes(10), 2, clock);

    @Test
    public void testConstructor() {
        assertNotNull(new CachingFeedClient(delegate, Duration.ofMinutes(10), 25, Clock.systemUTC()));
    }

    @Test
    public void testFirstCallGoesToTheDelegate() {
        when(clock.instant()).thenReturn(NOW);
        when(delegate.get(FEED)).thenReturn("body");
        assertEquals("body", client.get(FEED));
        verify(delegate).get(FEED);
    }

    @Test
    public void testFreshResponseComesFromTheCache() {
        when(clock.instant()).thenReturn(NOW, NOW, NOW, NOW.plus(Duration.ofMinutes(9)));
        when(delegate.get(FEED)).thenReturn("body");
        client.get(FEED);
        assertEquals("body", client.get(FEED));
        verify(delegate, times(1)).get(FEED);
    }

    @Test
    public void testExpiredResponseIsFetchedAgain() {
        when(clock.instant()).thenReturn(NOW, NOW, NOW, NOW.plus(Duration.ofMinutes(10)));
        when(delegate.get(FEED)).thenReturn("old", "new");
        client.get(FEED);
        assertEquals("new", client.get(FEED));
        verify(delegate, times(2)).get(FEED);
    }

    @Test
    public void testCallsBeyondTheHourlyLimitAreRefused() {
        when(clock.instant()).thenReturn(NOW);
        when(delegate.get(FEED)).thenReturn("body");
        when(delegate.get(OTHER)).thenReturn("other");
        client.get(FEED);
        client.get(OTHER);
        URI third = URI.create("https://neows.test/feed?start_date=2026-12-26");
        assertThrows(RateLimitExceededException.class, () -> client.get(third));
        verify(delegate, never()).get(third);
        assertEquals("body", client.get(FEED));
    }

    @Test
    public void testCallsOlderThanOneHourNoLongerCount() {
        URI third = URI.create("https://neows.test/feed?start_date=2026-12-26");
        when(delegate.get(third)).thenReturn("third");
        when(clock.instant()).thenReturn(NOW);
        client.get(FEED);
        client.get(OTHER);
        when(clock.instant()).thenReturn(NOW.plus(Duration.ofHours(1)));
        assertEquals("third", client.get(third));
    }

    @Test
    public void testFailedCallIsNotCachedButCounts() {
        when(clock.instant()).thenReturn(NOW);
        when(delegate.get(FEED)).thenThrow(new FeedUnavailableException("down")).thenReturn("body");
        assertThrows(FeedUnavailableException.class, () -> client.get(FEED));
        assertEquals("body", client.get(FEED));
        assertThrows(RateLimitExceededException.class, () -> client.get(OTHER));
    }
}
