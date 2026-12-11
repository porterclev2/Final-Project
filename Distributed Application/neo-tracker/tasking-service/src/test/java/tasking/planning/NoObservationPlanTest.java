package tasking.planning;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class NoObservationPlanTest {

    @Test
    public void testPlanIsEmpty() {
        assertTrue(new NoObservationPlan().plan().isEmpty());
    }
}
