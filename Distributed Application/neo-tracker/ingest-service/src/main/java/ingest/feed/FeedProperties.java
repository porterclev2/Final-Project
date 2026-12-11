package ingest.feed;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ingest")
public record FeedProperties(String neoWsUrl, String fireballUrl, String apiKey, boolean offline, Duration cacheTtl,
        int hourlyLimit) {
}
