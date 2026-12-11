package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.RestTemplate;

public class WatchServiceTest {

    ObjectViewRepository objects = mock(ObjectViewRepository.class);
    WatchRuleRepository rules = mock(WatchRuleRepository.class);
    AlertRepository alerts = mock(AlertRepository.class);
    RestTemplate rest = mock(RestTemplate.class);
    WatchService service = service();

    WatchService service() {
        RestTemplateBuilder builder = mock(RestTemplateBuilder.class);
        when(builder.build()).thenReturn(rest);
        return new WatchService(objects, rules, alerts, builder, "http://ingest", "http://tasking");
    }

    static ObjectView object(String id, String kind, String level, String approach, Double miss) {
        ObjectView object = new ObjectView();
        object.setObjectId(id);
        object.setName("(" + id + ")");
        object.setKind(kind);
        object.setLevel(level);
        object.setApproachTime(approach == null ? null : Instant.parse(approach));
        object.setMissDistanceKm(miss);
        return object;
    }

    static WatchRule rule(long id, String minLevel, String kind, Double maxMiss) {
        WatchRule rule = new WatchRule();
        rule.setId(id);
        rule.setOwner("Jade");
        rule.setMinLevel(minLevel);
        rule.setKind(kind);
        rule.setMaxMissDistanceKm(maxMiss);
        return rule;
    }

    static AssessmentDto assessment(String kind, String level, Double miss) {
        return new AssessmentDto("3901001", kind, "(2026 XA1)", Instant.parse("2026-12-11T06:42:00Z"), 97.25, miss, level,
                "ImpactCorridorRule", "reason");
    }

    @Test
    public void testConstructor() {
        assertNotNull(service());
    }

    @Test
    public void testRequestPoll() {
        PollRequest request = new PollRequest(LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-17"));
        UUID id = UUID.randomUUID();
        when(rest.postForObject("http://ingest/polls", request, PollAccepted.class)).thenReturn(new PollAccepted(id));
        assertEquals(id, service.requestPoll(request));
    }

    @Test
    public void testRequestPollSameDayIsValid() {
        PollRequest request = new PollRequest(LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-10"));
        when(rest.postForObject("http://ingest/polls", request, PollAccepted.class)).thenReturn(new PollAccepted(UUID.randomUUID()));
        assertNotNull(service.requestPoll(request));
    }

    @Test
    public void testRequestPollRejectsBadRange() {
        LocalDate day = LocalDate.parse("2026-12-10");
        assertThrows(IllegalArgumentException.class, () -> service.requestPoll(new PollRequest(day, day.minusDays(1))));
        assertThrows(IllegalArgumentException.class, () -> service.requestPoll(new PollRequest(null, day)));
        assertThrows(IllegalArgumentException.class, () -> service.requestPoll(new PollRequest(day, null)));
        assertThrows(IllegalArgumentException.class, () -> service.requestPoll(null));
        verify(rest, never()).postForObject(any(String.class), any(), any());
    }

    @Test
    public void testObjectsFiltersAndSorts() {
        ObjectView late = object("1", "ASTEROID", "HIGH", "2026-12-20T00:00:00Z", 1.0);
        ObjectView early = object("2", "ASTEROID", "LOW", "2026-12-11T00:00:00Z", 1.0);
        ObjectView fireball = object("3", "FIREBALL", "HIGH", "2026-12-05T00:00:00Z", null);
        ObjectView unknown = object("4", "ASTEROID", "HIGH", null, 1.0);
        when(objects.findAll()).thenReturn(List.of(late, unknown, early, fireball));
        assertEquals(List.of(fireball, early, late, unknown), service.objects(null, null));
        assertEquals(List.of(fireball, late, unknown), service.objects("HIGH", null));
        assertEquals(List.of(late, unknown), service.objects("HIGH", "ASTEROID"));
        assertEquals(List.of(fireball), service.objects(null, "FIREBALL"));
    }

    @Test
    public void testObjectsRejectsUnknownValues() {
        assertThrows(IllegalArgumentException.class, () -> service.objects("BOGUS", null));
        assertThrows(IllegalArgumentException.class, () -> service.objects(null, "COMET"));
    }

    @Test
    public void testObject() {
        ObjectView object = object("3901001", "ASTEROID", "HIGH", null, 1.0);
        TaskDto task = new TaskDto(UUID.randomUUID(), "3901001", "(3901001)", "QUEUED", null, Instant.EPOCH);
        when(objects.findById("3901001")).thenReturn(Optional.of(object));
        when(rest.getForObject("http://tasking/tasks?objectId={id}", TaskDto[].class, "3901001")).thenReturn(new TaskDto[] {task});
        assertEquals(new ObjectDetail(object, List.of(task)), service.object("3901001"));
    }

    @Test
    public void testObjectWithNoTaskBody() {
        ObjectView object = object("3901004", "ASTEROID", "NONE", null, 1.0);
        when(objects.findById("3901004")).thenReturn(Optional.of(object));
        assertEquals(List.of(), service.object("3901004").tasks());
    }

    @Test
    public void testObjectUnknown() {
        when(objects.findById("missing")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.object("missing"));
    }

    @Test
    public void testRequestObservation() {
        when(objects.findById("3901005")).thenReturn(Optional.of(object("3901005", "ASTEROID", "LOW", null, 1.0)));
        service.requestObservation("3901005");
        verify(rest).postForEntity("http://tasking/observations", Map.of("objectId", "3901005", "targetName", "(3901005)"), Void.class);
    }

    @Test
    public void testRequestObservationUnknown() {
        when(objects.findById("missing")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.requestObservation("missing"));
        verify(rest, never()).postForEntity(any(String.class), any(), any());
    }

    @Test
    public void testRules() {
        List<WatchRule> all = List.of(rule(1, "HIGH", null, null));
        when(rules.findAll()).thenReturn(all);
        assertEquals(all, service.rules());
    }

    @Test
    public void testAddRule() {
        when(rules.save(any(WatchRule.class))).thenAnswer(call -> call.getArgument(0));
        WatchRule saved = service.addRule(new WatchRuleRequest("Jade", "ELEVATED", "ASTEROID", 1922000.0));
        assertEquals("Jade", saved.getOwner());
        assertEquals("ELEVATED", saved.getMinLevel());
        assertEquals("ASTEROID", saved.getKind());
        assertEquals(1922000.0, saved.getMaxMissDistanceKm());
        assertEquals(null, service.addRule(new WatchRuleRequest("Kyle", "HIGH", null, null)).getKind());
    }

    @Test
    public void testAddRuleRejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> service.addRule(new WatchRuleRequest(" ", "HIGH", null, null)));
        assertThrows(IllegalArgumentException.class, () -> service.addRule(new WatchRuleRequest(null, "HIGH", null, null)));
        assertThrows(IllegalArgumentException.class, () -> service.addRule(new WatchRuleRequest("Jade", "SEVERE", null, null)));
        assertThrows(IllegalArgumentException.class, () -> service.addRule(new WatchRuleRequest("Jade", null, null, null)));
        assertThrows(IllegalArgumentException.class, () -> service.addRule(new WatchRuleRequest("Jade", "HIGH", "COMET", null)));
        verify(rules, never()).save(any());
    }

    @Test
    public void testDeleteRule() {
        when(rules.existsById(4L)).thenReturn(true);
        service.deleteRule(4L);
        verify(rules).deleteById(4L);
    }

    @Test
    public void testDeleteRuleUnknown() {
        assertThrows(NotFoundException.class, () -> service.deleteRule(9L));
        verify(rules, never()).deleteById(any());
    }

    @Test
    public void testAlertsNewestFirst() {
        Alert old = new Alert();
        old.setCreatedAt(Instant.parse("2026-12-10T00:00:00Z"));
        Alert recent = new Alert();
        recent.setCreatedAt(Instant.parse("2026-12-10T05:00:00Z"));
        when(alerts.findAll()).thenReturn(List.of(old, recent));
        assertEquals(List.of(recent, old), service.alerts());
    }

    @Test
    public void testTasks() {
        TaskDto task = new TaskDto(UUID.randomUUID(), "1", "x", "QUEUED", null, Instant.EPOCH);
        when(rest.getForObject("http://tasking/tasks", TaskDto[].class)).thenReturn(new TaskDto[] {task});
        when(rest.getForObject("http://tasking/tasks?status={status}", TaskDto[].class, "QUEUED")).thenReturn(new TaskDto[] {task});
        assertEquals(List.of(task), service.tasks(null));
        assertEquals(List.of(task), service.tasks("QUEUED"));
    }

    @Test
    public void testTasksRejectsUnknownStatus() {
        assertThrows(IllegalArgumentException.class, () -> service.tasks("BOGUS"));
    }

    @Test
    public void testTelescopes() {
        TelescopeDto scope = new TelescopeDto("scope-1", "PARKED", null, Instant.EPOCH);
        when(rest.getForObject("http://tasking/telescopes", TelescopeDto[].class)).thenReturn(new TelescopeDto[] {scope});
        assertEquals(List.of(scope), service.telescopes());
    }

    @Test
    public void testRecordAssessmentCreatesObject() {
        when(objects.findById("3901001")).thenReturn(Optional.empty());
        service.recordAssessment(assessment("ASTEROID", "HIGH", 312455.1));
        ArgumentCaptor<ObjectView> saved = ArgumentCaptor.forClass(ObjectView.class);
        verify(objects).save(saved.capture());
        ObjectView object = saved.getValue();
        assertEquals("3901001", object.getObjectId());
        assertEquals("ASTEROID", object.getKind());
        assertEquals("(2026 XA1)", object.getName());
        assertEquals(Instant.parse("2026-12-11T06:42:00Z"), object.getApproachTime());
        assertEquals(97.25, object.getDiameterMeters());
        assertEquals(312455.1, object.getMissDistanceKm());
        assertEquals("HIGH", object.getLevel());
        assertEquals("ImpactCorridorRule", object.getRule());
        assertEquals("reason", object.getReason());
        assertNotNull(object.getUpdatedAt());
    }

    @Test
    public void testRecordAssessmentUpdatesExistingObject() {
        ObjectView existing = object("3901001", "ASTEROID", "LOW", null, 1.0);
        when(objects.findById("3901001")).thenReturn(Optional.of(existing));
        service.recordAssessment(assessment("ASTEROID", "HIGH", 312455.1));
        assertEquals("HIGH", existing.getLevel());
        verify(objects).save(existing);
    }

    @Test
    public void testRecordAssessmentCreatesAlertForMatchingRule() {
        when(objects.findById("3901001")).thenReturn(Optional.empty());
        when(rules.findAll()).thenReturn(List.of(rule(1, "ELEVATED", "ASTEROID", 1922000.0)));
        service.recordAssessment(assessment("ASTEROID", "HIGH", 312455.1));
        ArgumentCaptor<Alert> saved = ArgumentCaptor.forClass(Alert.class);
        verify(alerts).save(saved.capture());
        Alert alert = saved.getValue();
        assertEquals(1L, alert.getRuleId());
        assertEquals("Jade", alert.getOwner());
        assertEquals("3901001", alert.getObjectId());
        assertEquals("(2026 XA1)", alert.getObjectName());
        assertEquals("HIGH", alert.getLevel());
        assertNotNull(alert.getCreatedAt());
    }

    @Test
    public void testRecordAssessmentSkipsExistingAlert() {
        when(objects.findById("3901001")).thenReturn(Optional.empty());
        when(rules.findAll()).thenReturn(List.of(rule(1, "LOW", null, null)));
        when(alerts.existsByRuleIdAndObjectId(1L, "3901001")).thenReturn(true);
        service.recordAssessment(assessment("ASTEROID", "HIGH", 312455.1));
        verify(alerts, never()).save(any());
    }

    @Test
    public void testRuleMatching() {
        when(objects.findById("3901001")).thenReturn(Optional.empty());
        when(rules.findAll()).thenReturn(List.of(rule(1, "HIGH", null, null), rule(2, "ELEVATED", "FIREBALL", null),
                rule(3, "LOW", null, 100000.0), rule(4, "NONE", null, null), rule(5, "ELEVATED", "ASTEROID", null)));
        service.recordAssessment(assessment("ASTEROID", "ELEVATED", 312455.1));
        ArgumentCaptor<Alert> saved = ArgumentCaptor.forClass(Alert.class);
        verify(alerts, times(2)).save(saved.capture());
        assertEquals(List.of(4L, 5L), saved.getAllValues().stream().map(Alert::getRuleId).toList());
    }

    @Test
    public void testRuleWithMaxMissDistanceNeedsDistance() {
        when(objects.findById("3901001")).thenReturn(Optional.empty());
        when(rules.findAll()).thenReturn(List.of(rule(1, "NONE", null, 1.0e9)));
        service.recordAssessment(assessment("FIREBALL", "ELEVATED", null));
        verify(alerts, never()).save(any());
        assertTrue(service.alerts().isEmpty());
    }
}
