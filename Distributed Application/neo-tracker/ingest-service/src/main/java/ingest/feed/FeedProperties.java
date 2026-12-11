package ingest.feed;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ingest")
public record FeedProperties(String neoWsUrl, String fireballUrl, String apiKey, boolean offline) {
}
