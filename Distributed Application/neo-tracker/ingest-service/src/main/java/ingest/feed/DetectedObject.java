package ingest.feed;

import java.time.Instant;

import common.events.ObjectDetected;
import common.events.ObjectKind;

public record DetectedObject(String objectId, ObjectKind kind, String name, Instant approachTime, Double diameterMeters,
        Double missDistanceKm, Double velocityKps, boolean hazardous, Double impactEnergyKt) {

    public ObjectDetected toEvent() {
        return ObjectDetected.of(objectId, kind, name, approachTime, diameterMeters, missDistanceKm, velocityKps, hazardous,
                impactEnergyKt);
    }
}
