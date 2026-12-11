package ingest.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.IOException;

import org.junit.jupiter.api.Test;

public class FeedUnavailableExceptionTest {

    @Test
    public void testMessageConstructor() {
        FeedUnavailableException e = new FeedUnavailableException("api.nasa.gov returned 503");
        assertEquals("api.nasa.gov returned 503", e.getMessage());
        assertNull(e.getCause());
    }

    @Test
    public void testCauseConstructor() {
        IOException cause = new IOException("timeout");
        FeedUnavailableException e = new FeedUnavailableException("api.nasa.gov is unavailable", cause);
        assertEquals("api.nasa.gov is unavailable", e.getMessage());
        assertSame(cause, e.getCause());
    }
}
