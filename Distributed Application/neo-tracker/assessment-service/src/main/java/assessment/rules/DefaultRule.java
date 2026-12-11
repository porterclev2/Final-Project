package assessment.rules;

import common.events.ObjectDetected;
import common.events.ThreatLevel;

public class DefaultRule extends ThreatRule {

    @Override
    protected boolean applies(ObjectDetected object) {
        return true;
    }

    @Override
    protected Verdict verdict(ObjectDetected object) {
        return new Verdict(ThreatLevel.LOW, "DefaultRule", "No other rule applies");
    }
}
