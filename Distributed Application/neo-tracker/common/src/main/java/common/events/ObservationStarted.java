package common.events;

import java.time.Instant;
import java.util.UUID;

public record ObservationStarted(UUID eventId, Instant occurredAt, UUID taskId, String telescopeId) implements Event {

    public static ObservationStarted of(UUID taskId, String telescopeId) {
        return new ObservationStarted(UUID.randomUUID(), Instant.now(), taskId, telescopeId);
    }
}
