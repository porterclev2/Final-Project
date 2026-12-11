package telescope;

import java.util.UUID;

public record TaskMessage(UUID taskId, String objectId, String targetName, int priority, int exposures, double exposureSeconds) {
}
