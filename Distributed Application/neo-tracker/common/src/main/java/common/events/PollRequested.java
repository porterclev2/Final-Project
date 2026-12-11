package common.events;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PollRequested(UUID eventId, Instant occurredAt, UUID pollId, LocalDate from, LocalDate to) implements Event {

    public static PollRequested of(UUID pollId, LocalDate from, LocalDate to) {
        return new PollRequested(UUID.randomUUID(), Instant.now(), pollId, from, to);
    }
}
