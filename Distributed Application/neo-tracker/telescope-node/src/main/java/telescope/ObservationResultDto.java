package telescope;

import java.util.UUID;

public record ObservationResultDto(UUID taskId, String telescopeId, int exposuresTaken, boolean success, String message) {
}
