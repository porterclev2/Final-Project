package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class ObservationAcceptedTest {

    ObservationAccepted dto = new ObservationAccepted("3901005", "REQUESTED");

    @Test
    public void testAccessors() {
        assertEquals("3901005", dto.objectId());
        assertEquals("REQUESTED", dto.status());
    }

    @Test
    public void testEquals() {
        assertEquals(new ObservationAccepted("3901005", "REQUESTED"), dto);
        assertNotEquals(new ObservationAccepted("3901001", "REQUESTED"), dto);
    }

    @Test
    public void testToString() {
        assertEquals("ObservationAccepted[objectId=3901005, status=REQUESTED]", dto.toString());
    }
}
