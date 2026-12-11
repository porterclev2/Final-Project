package ingest.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public class HttpFeedClientTest {

    HttpServer server;
    String base;
    HttpFeedClient client = new HttpFeedClient(HttpClient.newHttpClient(), Duration.ofMillis(500));

    @BeforeEach
    public void startServer() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/feed", exchange -> respond(exchange, 200, "{\"query\":\"" + exchange.getRequestURI().getQuery() + "\"}"));
        server.createContext("/down", exchange -> respond(exchange, 503, "busy"));
        server.createContext("/slow", exchange -> {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            respond(exchange, 200, "late");
        });
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        base = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    public void stopServer() {
        server.stop(0);
    }

    static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    @Test
    public void testConstructor() {
        assertNotNull(new HttpFeedClient(HttpClient.newHttpClient(), Duration.ofSeconds(10)));
    }

    @Test
    public void testGetReturnsTheBody() {
        assertEquals("{\"query\":\"start_date=2026-12-10\"}", client.get(URI.create(base + "/feed?start_date=2026-12-10")));
    }

    @Test
    public void testErrorStatusFails() {
        FeedUnavailableException e = assertThrows(FeedUnavailableException.class, () -> client.get(URI.create(base + "/down?api_key=KEY")));
        assertEquals("127.0.0.1/down returned 503", e.getMessage());
    }

    @Test
    public void testTimeoutFails() {
        FeedUnavailableException e = assertThrows(FeedUnavailableException.class, () -> client.get(URI.create(base + "/slow")));
        assertTrue(e.getMessage().endsWith("is unavailable"));
    }

    @Test
    public void testUnreachableServerFails() {
        server.stop(0);
        assertThrows(FeedUnavailableException.class, () -> client.get(URI.create(base + "/feed")));
    }
}
