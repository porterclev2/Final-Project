package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.UUID;

import org.junit.jupiter.api.Test;

public class PollAcceptedTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");

    PollAccepted dto = new PollAccepted(id);

    @Test
    public void testAccessors() {
        assertEquals(id, dto.pollId());
    }

    @Test
    public void testEquals() {
        assertEquals(new PollAccepted(id), dto);
        assertNotEquals(new PollAccepted(UUID.randomUUID()), dto);
    }

    @Test
    public void testToString() {
        assertEquals("PollAccepted[pollId=00000000-0000-0000-0000-000000000001]", dto.toString());
    }
}
