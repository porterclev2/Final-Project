package assessment.rules;

import common.events.ObjectDetected;
import common.events.ObjectKind;
import common.events.ThreatLevel;

public class FireballEnergyRule extends ThreatRule {

    private static final double ELEVATED_KT = 1.0;

    @Override
    protected boolean applies(ObjectDetected object) {
        return object.kind() == ObjectKind.FIREBALL;
    }

    @Override
    protected Verdict verdict(ObjectDetected object) {
        Double energy = object.impactEnergyKt();
        if (energy == null) {
            return new Verdict(ThreatLevel.LOW, "FireballEnergyRule", "No impact energy was reported");
        }
        if (energy >= ELEVATED_KT) {
            return new Verdict(ThreatLevel.ELEVATED, "FireballEnergyRule", "Impact energy of " + energy + " kt is at least 1 kt");
        }
        return new Verdict(ThreatLevel.LOW, "FireballEnergyRule", "Impact energy of " + energy + " kt is below 1 kt");
    }
}
