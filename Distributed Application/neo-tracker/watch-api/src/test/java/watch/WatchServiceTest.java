package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import common.events.ObjectAssessed;
import common.events.ObjectKind;
import common.events.ObservationRequested;
import common.events.PollRequested;
import common.events.TaskStatus;
import common.events.TaskStatusChanged;
import common.events.TelescopeMode;
import common.events.TelescopeStatusChanged;
import common.events.ThreatLevel;
import common.messaging.EventPublisher;
import common.messaging.Routing;

public class WatchServiceTest {

    ObjectViewRepository objects = mock(ObjectViewRepository.class);
    TaskViewRepository tasks = mock(TaskViewRepository.class);
    TelescopeViewRepository telescopes = mock(TelescopeViewRepository.class);
    WatchRuleRepository rules = mock(WatchRuleRepository.class);
    AlertRepository alerts = mock(AlertRepository.class);
    EventPublisher publisher = mock(EventPublisher.class);
    WatchService service = new WatchService(objects, tasks, telescopes, rules, alerts, publisher);

    static ObjectView object(String id, ObjectKind kind, ThreatLevel level, String approach) {
        ObjectView object = new ObjectView();
        object.setObjectId(id);
        object.setName("(" + id + ")");
        object.setKind(kind);
        object.setLevel(level);
        object.setApproachTime(approach == null ? null : Instant.parse(approach));
        object.setMissDistanceKm(1.0);
        return object;
    }

    static WatchRule rule(long id, ThreatLevel minLevel, ObjectKind kind) {
        WatchRule rule = new WatchRule();
        rule.setId(id);
        rule.setOwner("Jade");
        rule.setMinLevel(minLevel);
        rule.setKind(kind);
        return rule;
    }

    static ObjectAssessed assessed(ThreatLevel level) {
        return ObjectAssessed.of("3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.parse("2026-12-11T06:42:00Z"), 97.25,
                312455.1, level, "ImpactCorridorRule", "reason");
    }

    @Test
    public void testConstructor() {
        assertNotNull(new WatchService(objects, tasks, telescopes, rules, alerts, publisher));
    }

    @Test
    public void testRequestPollPublishesEvent() {
        PollRequest request = new PollRequest(LocalDate.parse("2026-12-10"), LocalDate.parse("2026-12-17"));
        UUID pollId = service.requestPoll(request);
        ArgumentCaptor<PollRequested> captor = ArgumentCaptor.forClass(PollRequested.class);
        verify(publisher).publish(eq(Routing.POLL_REQUESTED), captor.capture());
        assertEquals(pollId, captor.getValue().pollId());
        assertEquals(request.from(), captor.getValue().from());
        assertEquals(request.to(), captor.getValue().to());
    }

    @Test
    public void testRequestPollSameDayIsValid() {
        LocalDate day = LocalDate.parse("2026-12-10");
        assertNotNull(service.requestPoll(new PollRequest(day, day)));
    }

    @Test
    public void testRequestPollRejectsBadRange() {
        LocalDate day = LocalDate.parse("2026-12-10");
        assertThrows(IllegalArgumentException.class, () -> service.requestPoll(new PollRequest(day, day.minusDays(1))));
        assertThrows(IllegalArgumentException.class, () -> service.requestPoll(new PollRequest(null, day)));
        assertThrows(IllegalArgumentException.class, () -> service.requestPoll(new PollRequest(day, null)));
        assertThrows(IllegalArgumentException.class, () -> service.requestPoll(null));
        verify(publisher, never()).publish(any(), any());
    }

    @Test
    public void testObjectsFiltersAndSorts() {
        ObjectView late = object("1", ObjectKind.ASTEROID, ThreatLevel.HIGH, "2026-12-20T00:00:00Z");
        ObjectView early = object("2", ObjectKind.ASTEROID, ThreatLevel.LOW, "2026-12-11T00:00:00Z");
        ObjectView fireball = object("3", ObjectKind.FIREBALL, ThreatLevel.HIGH, "2026-12-05T00:00:00Z");
        ObjectView unknown = object("4", ObjectKind.ASTEROID, ThreatLevel.HIGH, null);
        when(objects.findAll()).thenReturn(List.of(late, unknown, early, fireball));
        assertEquals(List.of(fireball, early, late, unknown), service.objects(null, null));
        assertEquals(List.of(fireball, late, unknown), service.objects(ThreatLevel.HIGH, null));
        assertEquals(List.of(late, unknown), service.objects(ThreatLevel.HIGH, ObjectKind.ASTEROID));
        assertEquals(List.of(fireball), service.objects(null, ObjectKind.FIREBALL));
    }

    @Test
    public void testObject() {
        ObjectView object = object("3901001", ObjectKind.ASTEROID, ThreatLevel.HIGH, null);
        List<TaskView> list = List.of(new TaskView());
        when(objects.findById("3901001")).thenReturn(Optional.of(object));
        when(tasks.findByObjectId("3901001")).thenReturn(list);
        assertEquals(new ObjectDetail(object, list), service.object("3901001"));
    }

    @Test
    public void testObjectUnknown() {
        when(objects.findById("missing")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.object("missing"));
    }

    @Test
    public void testRequestObservationPublishesEvent() {
        when(objects.findById("3901005")).thenReturn(Optional.of(object("3901005", ObjectKind.ASTEROID, ThreatLevel.LOW, null)));
        service.requestObservation("3901005");
        ArgumentCaptor<ObservationRequested> captor = ArgumentCaptor.forClass(ObservationRequested.class);
        verify(publisher).publish(eq(Routing.OBSERVATION_REQUESTED), captor.capture());
        assertEquals("3901005", captor.getValue().objectId());
        assertEquals("(3901005)", captor.getValue().targetName());
        assertEquals("analyst", captor.getValue().requestedBy());
    }

    @Test
    public void testRequestObservationUnknown() {
        when(objects.findById("missing")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.requestObservation("missing"));
        verify(publisher, never()).publish(any(), any());
    }

    @Test
    public void testRules() {
        List<WatchRule> all = List.of(rule(1, ThreatLevel.HIGH, null));
        when(rules.findAll()).thenReturn(all);
        assertEquals(all, service.rules());
    }

    @Test
    public void testAddRule() {
        when(rules.save(any(WatchRule.class))).thenAnswer(call -> call.getArgument(0));
        WatchRule saved = service.addRule(new WatchRuleRequest("Jade", "ELEVATED", "ASTEROID", 1922000.0));
        assertEquals("Jade", saved.getOwner());
        assertEquals(ThreatLevel.ELEVATED, saved.getMinLevel());
        assertEquals(ObjectKind.ASTEROID, saved.getKind());
        assertEquals(1922000.0, saved.getMaxMissDistanceKm());
        assertNull(service.addRule(new WatchRuleRequest("Kyle", "HIGH", null, null)).getKind());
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
        List<TaskView> all = List.of(new TaskView(), new TaskView());
        List<TaskView> queued = List.of(new TaskView());
        when(tasks.findAll()).thenReturn(all);
        when(tasks.findByStatus(TaskStatus.QUEUED)).thenReturn(queued);
        assertEquals(all, service.tasks(null));
        assertEquals(queued, service.tasks(TaskStatus.QUEUED));
    }

    @Test
    public void testTelescopesSortedById() {
        TelescopeView two = new TelescopeView();
        two.setTelescopeId("scope-2");
        TelescopeView one = new TelescopeView();
        one.setTelescopeId("scope-1");
        when(telescopes.findAll()).thenReturn(List.of(two, one));
        assertEquals(List.of(one, two), service.telescopes());
    }

    @Test
    public void testRecordAssessmentCreatesObject() {
        when(objects.findById("3901001")).thenReturn(Optional.empty());
        ObjectAssessed event = assessed(ThreatLevel.HIGH);
        service.recordAssessment(event);
        ArgumentCaptor<ObjectView> saved = ArgumentCaptor.forClass(ObjectView.class);
        verify(objects).save(saved.capture());
        ObjectView object = saved.getValue();
        assertEquals("3901001", object.getObjectId());
        assertEquals(ObjectKind.ASTEROID, object.getKind());
        assertEquals("(2026 XA1)", object.getName());
        assertEquals(Instant.parse("2026-12-11T06:42:00Z"), object.getApproachTime());
        assertEquals(97.25, object.getDiameterMeters());
        assertEquals(312455.1, object.getMissDistanceKm());
        assertEquals(ThreatLevel.HIGH, object.getLevel());
        assertEquals("ImpactCorridorRule", object.getRule());
        assertEquals("reason", object.getReason());
        assertEquals(event.occurredAt(), object.getUpdatedAt());
    }

    @Test
    public void testRecordAssessmentUpdatesExistingObject() {
        ObjectView existing = object("3901001", ObjectKind.ASTEROID, ThreatLevel.LOW, null);
        when(objects.findById("3901001")).thenReturn(Optional.of(existing));
        service.recordAssessment(assessed(ThreatLevel.HIGH));
        assertEquals(ThreatLevel.HIGH, existing.getLevel());
        verify(objects).save(existing);
    }

    @Test
    public void testRecordAssessmentCreatesAlertsForMatchingRules() {
        when(objects.findById("3901001")).thenReturn(Optional.empty());
        when(rules.findAll()).thenReturn(List.of(rule(1, ThreatLevel.HIGH, null), rule(2, ThreatLevel.ELEVATED, ObjectKind.FIREBALL),
                rule(3, ThreatLevel.ELEVATED, ObjectKind.ASTEROID)));
        service.recordAssessment(assessed(ThreatLevel.ELEVATED));
        ArgumentCaptor<Alert> saved = ArgumentCaptor.forClass(Alert.class);
        verify(alerts, times(1)).save(saved.capture());
        Alert alert = saved.getValue();
        assertEquals(3L, alert.getRuleId());
        assertEquals("Jade", alert.getOwner());
        assertEquals("3901001", alert.getObjectId());
        assertEquals("(2026 XA1)", alert.getObjectName());
        assertEquals(ThreatLevel.ELEVATED, alert.getLevel());
        assertNotNull(alert.getCreatedAt());
    }

    @Test
    public void testRecordAssessmentSkipsExistingAlert() {
        when(objects.findById("3901001")).thenReturn(Optional.empty());
        when(rules.findAll()).thenReturn(List.of(rule(1, ThreatLevel.LOW, null)));
        when(alerts.existsByRuleIdAndObjectId(1L, "3901001")).thenReturn(true);
        service.recordAssessment(assessed(ThreatLevel.HIGH));
        verify(alerts, never()).save(any());
    }

    @Test
    public void testRecordTaskUpserts() {
        UUID id = UUID.randomUUID();
        when(tasks.findById(id)).thenReturn(Optional.empty());
        TaskStatusChanged event = TaskStatusChanged.of(id, "3901001", "(2026 XA1)", TaskStatus.IN_PROGRESS, "scope-1");
        service.recordTask(event);
        ArgumentCaptor<TaskView> saved = ArgumentCaptor.forClass(TaskView.class);
        verify(tasks).save(saved.capture());
        TaskView task = saved.getValue();
        assertEquals(id, task.getTaskId());
        assertEquals("3901001", task.getObjectId());
        assertEquals("(2026 XA1)", task.getTargetName());
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertEquals("scope-1", task.getTelescopeId());
        assertEquals(event.occurredAt(), task.getUpdatedAt());
        when(tasks.findById(id)).thenReturn(Optional.of(task));
        service.recordTask(TaskStatusChanged.of(id, "3901001", "(2026 XA1)", TaskStatus.COMPLETED, "scope-1"));
        assertEquals(TaskStatus.COMPLETED, task.getStatus());
    }

    @Test
    public void testRecordTelescopeUpserts() {
        when(telescopes.findById("scope-1")).thenReturn(Optional.empty());
        UUID task = UUID.randomUUID();
        TelescopeStatusChanged event = TelescopeStatusChanged.of("scope-1", TelescopeMode.EXPOSING, task);
        service.recordTelescope(event);
        ArgumentCaptor<TelescopeView> saved = ArgumentCaptor.forClass(TelescopeView.class);
        verify(telescopes).save(saved.capture());
        TelescopeView telescope = saved.getValue();
        assertEquals("scope-1", telescope.getTelescopeId());
        assertEquals(TelescopeMode.EXPOSING, telescope.getMode());
        assertEquals(task, telescope.getTaskId());
        assertEquals(event.occurredAt(), telescope.getUpdatedAt());
        when(telescopes.findById("scope-1")).thenReturn(Optional.of(telescope));
        service.recordTelescope(TelescopeStatusChanged.of("scope-1", TelescopeMode.PARKED, null));
        assertEquals(TelescopeMode.PARKED, telescope.getMode());
        assertNull(telescope.getTaskId());
    }
}
