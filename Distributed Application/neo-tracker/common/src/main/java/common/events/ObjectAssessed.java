package common.events;

import java.time.Instant;
import java.util.UUID;

public record ObjectAssessed(UUID eventId, Instant occurredAt, String objectId, ObjectKind kind, String name, Instant approachTime, Double diameterMeters, Double missDistanceKm, ThreatLevel level, String rule, String reason) implements Event {

    public static ObjectAssessed of(String objectId, ObjectKind kind, String name, Instant approachTime, Double diameterMeters, Double missDistanceKm, ThreatLevel level, String rule, String reason) {
        return new ObjectAssessed(UUID.randomUUID(), Instant.now(), objectId, kind, name, approachTime, diameterMeters, missDistanceKm, level, rule, reason);
    }
}
