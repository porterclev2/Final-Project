package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class WatchControllerTest {

    WatchService service = mock(WatchService.class);
    WatchController controller = new WatchController(service);

    @Test
    public void testConstructor() {
        assertNotNull(new WatchController(service));
    }

    @Test
    public void testPoll() {
        PollRequest request = new PollRequest(LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-17"));
        UUID id = UUID.randomUUID();
        when(service.requestPoll(request)).thenReturn(id);
        ResponseEntity<PollAccepted> response = controller.poll(request);
        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        assertEquals(new PollAccepted(id), response.getBody());
    }

    @Test
    public void testObjects() {
        List<ObjectView> objects = List.of(new ObjectView());
        when(service.objects("HIGH", "ASTEROID")).thenReturn(objects);
        assertSame(objects, controller.objects("HIGH", "ASTEROID"));
    }

    @Test
    public void testObject() {
        ObjectDetail detail = new ObjectDetail(new ObjectView(), List.of());
        when(service.object("3901001")).thenReturn(detail);
        assertSame(detail, controller.object("3901001"));
    }

    @Test
    public void testRequestObservation() {
        ResponseEntity<ObservationAccepted> response = controller.requestObservation("3901005");
        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        assertEquals(new ObservationAccepted("3901005", "REQUESTED"), response.getBody());
        verify(service).requestObservation("3901005");
    }

    @Test
    public void testRules() {
        List<WatchRule> rules = List.of(new WatchRule());
        when(service.rules()).thenReturn(rules);
        assertSame(rules, controller.rules());
    }

    @Test
    public void testAddRule() {
        WatchRuleRequest request = new WatchRuleRequest("Jade", "ELEVATED", "ASTEROID", null);
        WatchRule rule = new WatchRule();
        when(service.addRule(request)).thenReturn(rule);
        ResponseEntity<WatchRule> response = controller.addRule(request);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(rule, response.getBody());
    }

    @Test
    public void testDeleteRule() {
        assertEquals(HttpStatus.NO_CONTENT, controller.deleteRule(4L).getStatusCode());
        verify(service).deleteRule(4L);
    }

    @Test
    public void testAlerts() {
        List<Alert> alerts = List.of(new Alert());
        when(service.alerts()).thenReturn(alerts);
        assertSame(alerts, controller.alerts());
    }

    @Test
    public void testTasks() {
        List<TaskDto> tasks = List.of();
        when(service.tasks("QUEUED")).thenReturn(tasks);
        assertSame(tasks, controller.tasks("QUEUED"));
    }

    @Test
    public void testTelescopes() {
        List<TelescopeDto> telescopes = List.of();
        when(service.telescopes()).thenReturn(telescopes);
        assertSame(telescopes, controller.telescopes());
    }

    @Test
    public void testRecordAssessment() {
        AssessmentDto dto = new AssessmentDto("1", "ASTEROID", "x", null, null, null, "LOW", "DefaultRule", "r");
        assertEquals(HttpStatus.OK, controller.recordAssessment(dto).getStatusCode());
        verify(service).recordAssessment(dto);
    }
}
