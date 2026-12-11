package ingest.feed;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableConfigurationProperties(FeedProperties.class)
public class FeedConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }

    @Bean
    public DetectionFeed neoWsFeed(RestTemplate rest, FeedProperties properties) {
        return new NeoWsFeedAdapter(rest, properties.neoWsUrl(), properties.apiKey(), properties.offline());
    }

    @Bean
    public DetectionFeed fireballFeed(RestTemplate rest, FeedProperties properties) {
        return new FireballFeedAdapter(rest, properties.fireballUrl(), properties.offline());
    }
}
