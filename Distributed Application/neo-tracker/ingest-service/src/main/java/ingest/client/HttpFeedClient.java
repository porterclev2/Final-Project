package ingest.client;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HttpFeedClient implements FeedClient {

    private final HttpClient http;
    private final Duration timeout;

    public HttpFeedClient(HttpClient http, Duration timeout) {
        this.http = http;
        this.timeout = timeout;
    }

    @Override
    public String get(URI uri) {
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(timeout).GET().build();
        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new FeedUnavailableException(uri.getHost() + uri.getPath() + " is unavailable", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new FeedUnavailableException("Interrupted while calling " + uri.getHost() + uri.getPath(), e);
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new FeedUnavailableException(uri.getHost() + uri.getPath() + " returned " + response.statusCode());
        }
        return response.body();
    }
}
