package tasking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

public class TaskingControllerTest {

    TaskingService service = mock(TaskingService.class);
    TaskingController controller = new TaskingController(service);

    @Test
    public void testConstructor() {
        assertNotNull(new TaskingController(service));
    }

    @Test
    public void testOnAssessment() {
        AssessmentDto dto = new AssessmentDto("1", "ASTEROID", "x", Instant.EPOCH, 60.0, 1.0, "HIGH", "r", "why");
        assertEquals(HttpStatus.OK, controller.onAssessment(dto).getStatusCode());
        verify(service).planFor(dto);
    }

    @Test
    public void testRequestObservation() {
        assertEquals(HttpStatus.ACCEPTED, controller.requestObservation(new ObservationRequestDto("1", "x")).getStatusCode());
        verify(service).requestObservation("1", "x");
    }

    @Test
    public void testUpdateTelescopeUsesPathId() {
        UUID task = UUID.randomUUID();
        Instant now = Instant.now();
        assertEquals(HttpStatus.OK, controller.updateTelescope("scope-2", new TelescopeStatusDto("other", "SLEWING", task, now)).getStatusCode());
        verify(service).updateTelescope(new TelescopeStatusDto("scope-2", "SLEWING", task, now));
    }

    @Test
    public void testTasks() {
        List<TaskRecord> tasks = List.of(new TaskRecord());
        when(service.tasks("QUEUED", "1")).thenReturn(tasks);
        assertEquals(tasks, controller.tasks("QUEUED", "1"));
    }

    @Test
    public void testTelescopes() {
        List<TelescopeStatusDto> telescopes = List.of(new TelescopeStatusDto("scope-1", "PARKED", null, Instant.EPOCH));
        when(service.telescopes()).thenReturn(telescopes);
        assertEquals(telescopes, controller.telescopes());
    }
}
