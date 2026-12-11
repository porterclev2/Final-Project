package ingest.client;

import java.net.URI;

public class RateLimitExceededException extends FeedUnavailableException {

    public RateLimitExceededException(URI uri) {
        super("Hourly call limit reached, skipping " + uri.getHost() + uri.getPath());
    }
}
