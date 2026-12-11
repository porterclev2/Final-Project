package ingest.client;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class CachingFeedClient implements FeedClient {

    private final FeedClient delegate;
    private final Duration ttl;
    private final int hourlyLimit;
    private final Clock clock;
    private final Map<URI, CachedResponse> cache = new HashMap<>();
    private final Deque<Instant> calls = new ArrayDeque<>();

    public CachingFeedClient(FeedClient delegate, Duration ttl, int hourlyLimit, Clock clock) {
        this.delegate = delegate;
        this.ttl = ttl;
        this.hourlyLimit = hourlyLimit;
        this.clock = clock;
    }

    @Override
    public synchronized String get(URI uri) {
        CachedResponse cached = cache.get(uri);
        if (cached != null && cached.fetchedAt().plus(ttl).isAfter(clock.instant())) {
            return cached.body();
        }
        dropCallsOlderThanOneHour();
        if (calls.size() >= hourlyLimit) {
            throw new RateLimitExceededException(uri);
        }
        calls.add(clock.instant());
        String body = delegate.get(uri);
        cache.put(uri, new CachedResponse(body, clock.instant()));
        return body;
    }

    private void dropCallsOlderThanOneHour() {
        Instant hourAgo = clock.instant().minus(Duration.ofHours(1));
        while (!calls.isEmpty() && !calls.peekFirst().isAfter(hourAgo)) {
            calls.pollFirst();
        }
    }
}
