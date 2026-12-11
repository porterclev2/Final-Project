package assessment.rules;

import common.events.ObjectDetected;
import common.events.ThreatLevel;

public class ImpactCorridorRule extends ThreatRule {

    private static final double LUNAR_DISTANCE_KM = 384400;
    private static final double MIN_DIAMETER_M = 50;

    @Override
    protected boolean applies(ObjectDetected object) {
        return object.missDistanceKm() != null && object.missDistanceKm() < LUNAR_DISTANCE_KM
                && object.diameterMeters() != null && object.diameterMeters() >= MIN_DIAMETER_M;
    }

    @Override
    protected Verdict verdict(ObjectDetected object) {
        return new Verdict(ThreatLevel.HIGH, "ImpactCorridorRule", "Passes " + Math.round(object.missDistanceKm())
                + " km away, inside 1 lunar distance, and is " + Math.round(object.diameterMeters()) + " m wide");
    }
}
