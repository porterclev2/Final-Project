package common.events;

import java.time.Instant;
import java.util.UUID;

public record ObservationCompleted(UUID eventId, Instant occurredAt, UUID taskId, String telescopeId, int exposuresTaken, boolean success, String message) implements Event {

    public static ObservationCompleted of(UUID taskId, String telescopeId, int exposuresTaken, boolean success, String message) {
        return new ObservationCompleted(UUID.randomUUID(), Instant.now(), taskId, telescopeId, exposuresTaken, success, message);
    }
}
