package tasking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class ObservationRequestDtoTest {

    ObservationRequestDto dto = new ObservationRequestDto("3901001", "(2026 XA1)");

    @Test
    public void testAccessors() {
        assertEquals("3901001", dto.objectId());
        assertEquals("(2026 XA1)", dto.targetName());
    }

    @Test
    public void testEquals() {
        assertEquals(new ObservationRequestDto("3901001", "(2026 XA1)"), dto);
        assertNotEquals(new ObservationRequestDto("3901002", "(2026 XA1)"), dto);
    }

    @Test
    public void testToString() {
        assertEquals("ObservationRequestDto[objectId=3901001, targetName=(2026 XA1)]", dto.toString());
    }
}
