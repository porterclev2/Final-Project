package tasking.planning;

import java.util.List;

public class SingleObservationPlan implements ObservationPlan {

    private static final int PRIORITY = 5;
    private static final int EXPOSURES = 3;
    private static final double EXPOSURE_SECONDS = 30.0;

    @Override
    public List<PlannedObservation> plan() {
        return List.of(new PlannedObservation(PRIORITY, EXPOSURES, EXPOSURE_SECONDS));
    }
}
