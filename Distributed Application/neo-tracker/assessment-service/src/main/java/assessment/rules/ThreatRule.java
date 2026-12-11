package assessment.rules;

import common.events.ObjectDetected;

public abstract class ThreatRule {

    private ThreatRule next;

    public ThreatRule then(ThreatRule next) {
        this.next = next;
        return next;
    }

    public Verdict evaluate(ObjectDetected object) {
        if (applies(object)) {
            return verdict(object);
        }
        if (next == null) {
            throw new IllegalStateException("No rule applies to " + object.objectId());
        }
        return next.evaluate(object);
    }

    protected abstract boolean applies(ObjectDetected object);

    protected abstract Verdict verdict(ObjectDetected object);
}
