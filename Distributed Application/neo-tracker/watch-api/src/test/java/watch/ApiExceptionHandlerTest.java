package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;

public class ApiExceptionHandlerTest {

    ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    public void testNotFound() {
        ResponseEntity<Map<String, String>> response = handler.notFound(new NotFoundException("No object with id 1"));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(Map.of("error", "No object with id 1"), response.getBody());
    }

    @Test
    public void testBadRequest() {
        ResponseEntity<Map<String, String>> response = handler.badRequest(new IllegalArgumentException("Unknown level: X"));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Map.of("error", "Unknown level: X"), response.getBody());
    }

    @Test
    public void testUpstreamFailed() {
        ResponseEntity<Map<String, String>> response = handler.upstreamFailed(new ResourceAccessException("down"));
        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        assertEquals(Map.of("error", "Upstream service failed: down"), response.getBody());
    }
}
