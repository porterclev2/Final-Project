package tasking.planning;

import java.util.EnumMap;
import java.util.Map;

import common.events.ObjectAssessed;
import common.events.ObjectKind;
import common.events.ThreatLevel;

public class PlanSelector {

    private final Map<ThreatLevel, ObservationPlan> plans = new EnumMap<>(ThreatLevel.class);
    private final ObservationPlan requestPlan = new SingleObservationPlan();

    public PlanSelector() {
        plans.put(ThreatLevel.HIGH, new CampaignObservationPlan(3));
        plans.put(ThreatLevel.ELEVATED, new SingleObservationPlan());
        plans.put(ThreatLevel.LOW, new NoObservationPlan());
        plans.put(ThreatLevel.NONE, new NoObservationPlan());
    }

    public ObservationPlan forAssessment(ObjectAssessed event) {
        if (event.kind() == ObjectKind.FIREBALL) {
            return new NoObservationPlan();
        }
        return plans.get(event.level());
    }

    public ObservationPlan forRequest() {
        return requestPlan;
    }
}
