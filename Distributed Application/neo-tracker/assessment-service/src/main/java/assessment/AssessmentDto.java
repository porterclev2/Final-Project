package assessment;

import java.time.Instant;

public record AssessmentDto(String objectId, String kind, String name, Instant approachTime, Double diameterMeters,
        Double missDistanceKm, String level, String rule, String reason) {
}
