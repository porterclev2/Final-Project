package assessment.rules;

import common.events.ObjectDetected;
import common.events.ThreatLevel;

public class CloseApproachRule extends ThreatRule {

    private static final double MAX_DISTANCE_KM = 1922000;

    @Override
    protected boolean applies(ObjectDetected object) {
        return object.missDistanceKm() != null && object.missDistanceKm() < MAX_DISTANCE_KM;
    }

    @Override
    protected Verdict verdict(ObjectDetected object) {
        return new Verdict(ThreatLevel.ELEVATED, "CloseApproachRule",
                "Passes " + Math.round(object.missDistanceKm()) + " km away, inside 5 lunar distances");
    }
}
