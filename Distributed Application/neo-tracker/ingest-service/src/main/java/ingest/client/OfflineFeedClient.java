package ingest.client;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class OfflineFeedClient implements FeedClient {

    private final Map<String, String> resources;

    public OfflineFeedClient(Map<String, String> resources) {
        this.resources = resources;
    }

    @Override
    public String get(URI uri) {
        String resource = resources.entrySet().stream()
                .filter(entry -> uri.toString().startsWith(entry.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElseThrow(() -> new FeedUnavailableException("No offline response for " + uri.getHost() + uri.getPath()));
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new FeedUnavailableException("Missing offline resource " + resource);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new FeedUnavailableException("Could not read offline resource " + resource, e);
        }
    }
}
