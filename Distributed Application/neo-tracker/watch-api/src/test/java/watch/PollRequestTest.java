package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

public class PollRequestTest {

    LocalDate from = LocalDate.parse("2026-12-10");
    LocalDate to = LocalDate.parse("2026-12-17");

    PollRequest dto = new PollRequest(from, to);

    @Test
    public void testAccessors() {
        assertEquals(from, dto.from());
        assertEquals(to, dto.to());
    }

    @Test
    public void testEquals() {
        assertEquals(new PollRequest(from, to), dto);
        assertNotEquals(new PollRequest(from, from), dto);
    }

    @Test
    public void testToString() {
        assertEquals("PollRequest[from=2026-12-10, to=2026-12-17]", dto.toString());
    }
}
