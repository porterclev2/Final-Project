package tasking.planning;

import java.util.Collections;
import java.util.List;

public class CampaignObservationPlan implements ObservationPlan {

    private static final int PRIORITY = 9;
    private static final int EXPOSURES = 5;
    private static final double EXPOSURE_SECONDS = 20.0;

    private final int telescopes;

    public CampaignObservationPlan(int telescopes) {
        this.telescopes = telescopes;
    }

    @Override
    public List<PlannedObservation> plan() {
        return Collections.nCopies(telescopes, new PlannedObservation(PRIORITY, EXPOSURES, EXPOSURE_SECONDS));
    }
}
