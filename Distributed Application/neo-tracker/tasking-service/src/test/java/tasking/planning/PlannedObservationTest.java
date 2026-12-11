package tasking.planning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class PlannedObservationTest {

    PlannedObservation observation = new PlannedObservation(9, 5, 20.0);

    @Test
    public void testAccessors() {
        assertEquals(9, observation.priority());
        assertEquals(5, observation.exposures());
        assertEquals(20.0, observation.exposureSeconds());
    }

    @Test
    public void testEquals() {
        assertEquals(new PlannedObservation(9, 5, 20.0), observation);
        assertNotEquals(new PlannedObservation(5, 5, 20.0), observation);
    }

    @Test
    public void testToString() {
        assertEquals("PlannedObservation[priority=9, exposures=5, exposureSeconds=20.0]", observation.toString());
    }
}
