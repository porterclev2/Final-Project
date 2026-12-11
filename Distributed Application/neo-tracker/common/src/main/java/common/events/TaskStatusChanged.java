package common.events;

import java.time.Instant;
import java.util.UUID;

public record TaskStatusChanged(UUID eventId, Instant occurredAt, UUID taskId, String objectId, String targetName, TaskStatus status, String telescopeId) implements Event {

    public static TaskStatusChanged of(UUID taskId, String objectId, String targetName, TaskStatus status, String telescopeId) {
        return new TaskStatusChanged(UUID.randomUUID(), Instant.now(), taskId, objectId, targetName, status, telescopeId);
    }
}
