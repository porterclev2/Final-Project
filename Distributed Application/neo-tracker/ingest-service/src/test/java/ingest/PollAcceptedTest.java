package ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.UUID;

import org.junit.jupiter.api.Test;

public class PollAcceptedTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    PollAccepted accepted = new PollAccepted(id);

    @Test
    public void testPollId() {
        assertEquals(id, accepted.pollId());
    }

    @Test
    public void testEquals() {
        assertEquals(new PollAccepted(id), accepted);
        assertNotEquals(new PollAccepted(UUID.randomUUID()), accepted);
    }

    @Test
    public void testToString() {
        assertEquals("PollAccepted[pollId=00000000-0000-0000-0000-000000000001]", accepted.toString());
    }
}
