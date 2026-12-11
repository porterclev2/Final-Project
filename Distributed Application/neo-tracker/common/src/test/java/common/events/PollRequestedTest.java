package common.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;

public class PollRequestedTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    Instant at = Instant.parse("2026-12-10T00:00:00Z");
    PollRequested event = new PollRequested(id, at, UUID.fromString("00000000-0000-0000-0000-000000000002"), LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-10"));

    @Test
    public void testAccessors() {
        assertEquals(id, event.eventId());
        assertEquals(at, event.occurredAt());
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000002"), event.pollId());
        assertEquals(LocalDate.parse("2026-12-10"), event.from());
        assertEquals(LocalDate.parse("2026-12-10"), event.to());
    }

    @Test
    public void testOf() {
        PollRequested made = PollRequested.of(UUID.fromString("00000000-0000-0000-0000-000000000002"), LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-10"));
        assertNotNull(made.eventId());
        assertNotNull(made.occurredAt());
        assertNotEquals(PollRequested.of(UUID.fromString("00000000-0000-0000-0000-000000000002"), LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-10")).eventId(), made.eventId());
        assertEquals(new PollRequested(made.eventId(), made.occurredAt(), UUID.fromString("00000000-0000-0000-0000-000000000002"), LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-10")), made);
    }

    @Test
    public void testEquals() {
        assertEquals(new PollRequested(id, at, UUID.fromString("00000000-0000-0000-0000-000000000002"), LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-10")), event);
        assertNotEquals(new PollRequested(UUID.randomUUID(), at, UUID.fromString("00000000-0000-0000-0000-000000000002"), LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-10")), event);
    }

    @Test
    public void testIsEvent() {
        Event asEvent = event;
        assertEquals(id, asEvent.eventId());
    }

    @Test
    public void testToString() {
        assertEquals("PollRequested[eventId=00000000-0000-0000-0000-000000000001, occurredAt=2026-12-10T00:00:00Z, pollId=00000000-0000-0000-0000-000000000002, from=2026-12-10, to=2026-12-10]", event.toString());
    }
}
