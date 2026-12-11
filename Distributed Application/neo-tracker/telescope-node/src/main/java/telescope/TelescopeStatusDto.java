package telescope;

import java.time.Instant;
import java.util.UUID;

public record TelescopeStatusDto(String telescopeId, String status, UUID taskId, Instant updatedAt) {
}
