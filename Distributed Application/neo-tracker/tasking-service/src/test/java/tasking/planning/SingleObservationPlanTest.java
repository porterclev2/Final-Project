package tasking.planning;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

public class SingleObservationPlanTest {

    @Test
    public void testPlanIsOneObservation() {
        assertEquals(List.of(new PlannedObservation(5, 3, 30.0)), new SingleObservationPlan().plan());
    }
}
