package ingest.feed;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.util.Map;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ingest.client.CachingFeedClient;
import ingest.client.FeedClient;
import ingest.client.HttpFeedClient;
import ingest.client.OfflineFeedClient;

@Configuration
@EnableConfigurationProperties(FeedProperties.class)
public class FeedConfig {

    @Bean
    public FeedClient feedClient(FeedProperties properties) {
        FeedClient subject = properties.offline()
                ? new OfflineFeedClient(Map.of(properties.neoWsUrl(), "offline/neows-feed.json",
                        properties.fireballUrl(), "offline/fireballs.json"))
                : new HttpFeedClient(HttpClient.newHttpClient(), Duration.ofSeconds(10));
        return new CachingFeedClient(subject, properties.cacheTtl(), properties.hourlyLimit(), Clock.systemUTC());
    }

    @Bean
    public DetectionFeed neoWsFeed(FeedClient client, FeedProperties properties) {
        return new NeoWsFeedAdapter(client, properties.neoWsUrl(), properties.apiKey());
    }

    @Bean
    public DetectionFeed fireballFeed(FeedClient client, FeedProperties properties) {
        return new FireballFeedAdapter(client, properties.fireballUrl());
    }
}
