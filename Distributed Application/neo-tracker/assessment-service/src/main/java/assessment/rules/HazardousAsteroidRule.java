package assessment.rules;

import common.events.ObjectDetected;
import common.events.ThreatLevel;

public class HazardousAsteroidRule extends ThreatRule {

    @Override
    protected boolean applies(ObjectDetected object) {
        return object.hazardous();
    }

    @Override
    protected Verdict verdict(ObjectDetected object) {
        return new Verdict(ThreatLevel.ELEVATED, "HazardousAsteroidRule", "NASA flags it as a potentially hazardous asteroid");
    }
}
