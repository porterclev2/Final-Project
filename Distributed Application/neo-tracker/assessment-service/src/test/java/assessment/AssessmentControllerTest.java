package assessment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

public class AssessmentControllerTest {

    AssessmentService service = mock(AssessmentService.class);
    AssessmentController controller = new AssessmentController(service);

    @Test
    public void testConstructor() {
        assertNotNull(new AssessmentController(service));
    }

    @Test
    public void testAssess() {
        DetectedObjectDto dto = new DetectedObjectDto("1", "ASTEROID", "x", Instant.EPOCH, 10.0, 1.0e7, 5.0, false, null);
        assertEquals(HttpStatus.OK, controller.assess(dto).getStatusCode());
        verify(service).assess(dto);
    }
}
