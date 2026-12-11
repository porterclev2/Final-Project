package watch;

import java.time.Instant;
import java.util.UUID;

public record TaskDto(UUID taskId, String objectId, String targetName, String status, String telescopeId, Instant updatedAt) {
}
