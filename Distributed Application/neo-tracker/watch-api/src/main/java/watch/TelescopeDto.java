package watch;

import java.time.Instant;
import java.util.UUID;

public record TelescopeDto(String telescopeId, String status, UUID taskId, Instant updatedAt) {
}
