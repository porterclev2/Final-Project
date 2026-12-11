package telescope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.UUID;

import org.junit.jupiter.api.Test;

public class ObservationResultDtoTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    ObservationResultDto dto = new ObservationResultDto(id, "scope-1", 5, true, "done");

    @Test
    public void testAccessors() {
        assertEquals(id, dto.taskId());
        assertEquals("scope-1", dto.telescopeId());
        assertEquals(5, dto.exposuresTaken());
        assertEquals(true, dto.success());
        assertEquals("done", dto.message());
    }

    @Test
    public void testEquals() {
        assertEquals(new ObservationResultDto(id, "scope-1", 5, true, "done"), dto);
        assertNotEquals(new ObservationResultDto(id, "scope-1", 5, false, "done"), dto);
    }

    @Test
    public void testToString() {
        assertEquals("ObservationResultDto[taskId=00000000-0000-0000-0000-000000000001, telescopeId=scope-1, exposuresTaken=5, success=true, message=done]", dto.toString());
    }
}
