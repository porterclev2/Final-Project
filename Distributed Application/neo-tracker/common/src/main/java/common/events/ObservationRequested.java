package common.events;

import java.time.Instant;
import java.util.UUID;

public record ObservationRequested(UUID eventId, Instant occurredAt, String objectId, String targetName, String requestedBy) implements Event {

    public static ObservationRequested of(String objectId, String targetName, String requestedBy) {
        return new ObservationRequested(UUID.randomUUID(), Instant.now(), objectId, targetName, requestedBy);
    }
}
