package assessment;

import java.time.Instant;

public record DetectedObjectDto(String objectId, String kind, String name, Instant approachTime, Double diameterMeters,
        Double missDistanceKm, Double velocityKps, boolean hazardous, Double impactEnergyKt) {
}
