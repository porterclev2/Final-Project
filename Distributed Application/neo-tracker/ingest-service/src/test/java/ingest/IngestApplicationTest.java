package ingest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import common.messaging.EventPublisher;
import common.messaging.MessagingConfig;
import ingest.client.CachingFeedClient;
import ingest.client.FeedClient;
import ingest.feed.DetectionFeed;
import ingest.feed.FeedProperties;
import ingest.messaging.PollRequestedHandler;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = "spring.rabbitmq.listener.simple.auto-startup=false")
public class IngestApplicationTest {

    @Autowired
    ApplicationContext context;

    @Test
    public void testContextLoads() {
        assertNotNull(context.getBean(IngestService.class));
        assertNotNull(context.getBean(PollRequestedHandler.class));
        assertNotNull(context.getBean(EventPublisher.class));
        assertNotNull(context.getBean(MessagingConfig.class));
        assertEquals(2, context.getBeansOfType(DetectionFeed.class).size());
        FeedProperties properties = context.getBean(FeedProperties.class);
        assertEquals("https://api.nasa.gov/neo/rest/v1/feed", properties.neoWsUrl());
        assertEquals("https://ssd-api.jpl.nasa.gov/fireball.api", properties.fireballUrl());
        assertNotNull(properties.apiKey());
        assertEquals(Duration.ofMinutes(10), properties.cacheTtl());
        assertEquals(25, properties.hourlyLimit());
        assertInstanceOf(CachingFeedClient.class, context.getBean(FeedClient.class));
    }

    @Test
    public void testMain() {
        assertDoesNotThrow(() -> IngestApplication.main(new String[] {"--server.port=0", "--spring.main.web-application-type=none",
                "--spring.rabbitmq.listener.simple.auto-startup=false"}));
    }
}
