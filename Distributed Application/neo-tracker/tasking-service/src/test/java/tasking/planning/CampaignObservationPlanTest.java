package tasking.planning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

public class CampaignObservationPlanTest {

    @Test
    public void testConstructor() {
        assertNotNull(new CampaignObservationPlan(3));
    }

    @Test
    public void testPlanHasOneObservationPerTelescope() {
        PlannedObservation observation = new PlannedObservation(9, 5, 20.0);
        assertEquals(List.of(observation, observation, observation), new CampaignObservationPlan(3).plan());
        assertEquals(List.of(observation, observation), new CampaignObservationPlan(2).plan());
    }

    @Test
    public void testNoTelescopesPlansNothing() {
        assertTrue(new CampaignObservationPlan(0).plan().isEmpty());
    }
}
