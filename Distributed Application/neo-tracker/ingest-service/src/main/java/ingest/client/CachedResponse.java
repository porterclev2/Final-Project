package ingest.client;

import java.time.Instant;

public record CachedResponse(String body, Instant fetchedAt) {
}
