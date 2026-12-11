package assessment.rules;

import common.events.ObjectDetected;
import common.events.ThreatLevel;

public class DistantObjectRule extends ThreatRule {

    private static final double MIN_DISTANCE_KM = 7479894;

    @Override
    protected boolean applies(ObjectDetected object) {
        return object.missDistanceKm() != null && object.missDistanceKm() > MIN_DISTANCE_KM;
    }

    @Override
    protected Verdict verdict(ObjectDetected object) {
        return new Verdict(ThreatLevel.NONE, "DistantObjectRule",
                "Passes " + Math.round(object.missDistanceKm()) + " km away, farther than 0.05 AU");
    }
}
