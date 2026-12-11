package tasking.planning;

import java.util.List;

public class NoObservationPlan implements ObservationPlan {

    @Override
    public List<PlannedObservation> plan() {
        return List.of();
    }
}
