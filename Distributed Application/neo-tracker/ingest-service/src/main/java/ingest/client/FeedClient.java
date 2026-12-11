package ingest.client;

import java.net.URI;

public interface FeedClient {

    String get(URI uri);
}
