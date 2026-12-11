package common.events;

import java.time.Instant;
import java.util.UUID;

public record ObjectDetected(UUID eventId, Instant occurredAt, String objectId, ObjectKind kind, String name, Instant approachTime, Double diameterMeters, Double missDistanceKm, Double velocityKps, boolean hazardous, Double impactEnergyKt) implements Event {

    public static ObjectDetected of(String objectId, ObjectKind kind, String name, Instant approachTime, Double diameterMeters, Double missDistanceKm, Double velocityKps, boolean hazardous, Double impactEnergyKt) {
        return new ObjectDetected(UUID.randomUUID(), Instant.now(), objectId, kind, name, approachTime, diameterMeters, missDistanceKm, velocityKps, hazardous, impactEnergyKt);
    }
}
