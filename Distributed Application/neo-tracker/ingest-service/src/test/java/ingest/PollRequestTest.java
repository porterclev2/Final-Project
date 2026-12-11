package ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

public class PollRequestTest {

    PollRequest request = new PollRequest(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 17));

    @Test
    public void testFrom() {
        assertEquals(LocalDate.of(2026, 12, 10), request.from());
    }

    @Test
    public void testTo() {
        assertEquals(LocalDate.of(2026, 12, 17), request.to());
    }

    @Test
    public void testEquals() {
        assertEquals(new PollRequest(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 17)), request);
        assertNotEquals(new PollRequest(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 11)), request);
    }

    @Test
    public void testToString() {
        assertEquals("PollRequest[from=2026-12-10, to=2026-12-17]", request.toString());
    }
}
