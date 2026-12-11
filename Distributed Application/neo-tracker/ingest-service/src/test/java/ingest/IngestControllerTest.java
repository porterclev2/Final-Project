package ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class IngestControllerTest {

    IngestService service = mock(IngestService.class);
    IngestController controller = new IngestController(service);

    @Test
    public void testConstructor() {
        assertNotNull(new IngestController(service));
    }

    @Test
    public void testPollAcceptsAndRunsInBackground() {
        LocalDate from = LocalDate.of(2026, 12, 10);
        LocalDate to = LocalDate.of(2026, 12, 17);
        ResponseEntity<PollAccepted> response = controller.poll(new PollRequest(from, to));
        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        assertNotNull(response.getBody().pollId());
        verify(service, timeout(2000)).poll(from, to);
    }
}
