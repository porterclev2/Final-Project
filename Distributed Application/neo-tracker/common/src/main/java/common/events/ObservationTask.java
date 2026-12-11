package common.events;

import java.time.Instant;
import java.util.UUID;

public record ObservationTask(UUID eventId, Instant occurredAt, UUID taskId, String objectId, String targetName, int priority, int exposures, double exposureSeconds) implements Event {

    public static ObservationTask of(UUID taskId, String objectId, String targetName, int priority, int exposures, double exposureSeconds) {
        return new ObservationTask(UUID.randomUUID(), Instant.now(), taskId, objectId, targetName, priority, exposures, exposureSeconds);
    }
}
