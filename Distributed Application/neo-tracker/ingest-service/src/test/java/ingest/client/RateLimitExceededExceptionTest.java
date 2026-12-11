package ingest.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.net.URI;

import org.junit.jupiter.api.Test;

public class RateLimitExceededExceptionTest {

    @Test
    public void testConstructorHidesTheQuery() {
        RateLimitExceededException e = new RateLimitExceededException(URI.create("https://api.nasa.gov/neo/rest/v1/feed?api_key=SECRET"));
        assertEquals("Hourly call limit reached, skipping api.nasa.gov/neo/rest/v1/feed", e.getMessage());
        assertInstanceOf(FeedUnavailableException.class, e);
    }
}
