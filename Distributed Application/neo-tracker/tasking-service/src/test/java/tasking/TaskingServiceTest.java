package tasking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import common.events.ObjectAssessed;
import common.events.ObjectKind;
import common.events.ObservationCompleted;
import common.events.ObservationRequested;
import common.events.ObservationStarted;
import common.events.ObservationTask;
import common.events.TaskStatus;
import common.events.TaskStatusChanged;
import common.events.ThreatLevel;
import common.messaging.EventPublisher;
import common.messaging.Routing;
import tasking.planning.PlanSelector;
import tasking.planning.PlannedObservation;

public class TaskingServiceTest {

    TaskRepository repository = mock(TaskRepository.class);
    EventPublisher publisher = mock(EventPublisher.class);
    TaskingService service = new TaskingService(repository, publisher);

    static ObjectAssessed assessed(ObjectKind kind, ThreatLevel level) {
        return ObjectAssessed.of("3901001", kind, "(2026 XA1)", Instant.EPOCH, 97.25, 312455.1, level, "rule", "reason");
    }

    static TaskRecord task(TaskStatus status) {
        TaskRecord task = new TaskRecord();
        task.setTaskId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        task.setObjectId("3901001");
        task.setTargetName("(2026 XA1)");
        task.setStatus(status);
        return task;
    }

    List<ObservationTask> sentTasks(int count) {
        ArgumentCaptor<ObservationTask> captor = ArgumentCaptor.forClass(ObservationTask.class);
        verify(publisher, times(count)).sendTask(captor.capture());
        return captor.getAllValues();
    }

    List<TaskStatusChanged> statuses(int count) {
        ArgumentCaptor<TaskStatusChanged> captor = ArgumentCaptor.forClass(TaskStatusChanged.class);
        verify(publisher, times(count)).publish(eq(Routing.TASK_STATUS), captor.capture());
        return captor.getAllValues();
    }

    @Test
    public void testConstructor() {
        assertNotNull(new TaskingService(repository, publisher));
    }

    @Test
    public void testConstructorWithSelector() {
        assertNotNull(new TaskingService(new PlanSelector(), repository, publisher));
    }

    @Test
    public void testOnAssessedDispatchesTheSelectedPlan() {
        PlanSelector plans = mock(PlanSelector.class);
        ObjectAssessed event = assessed(ObjectKind.ASTEROID, ThreatLevel.LOW);
        when(plans.forAssessment(event)).thenReturn(() -> List.of(new PlannedObservation(7, 2, 10.0), new PlannedObservation(1, 1, 5.0)));
        new TaskingService(plans, repository, publisher).onAssessed(event);
        List<ObservationTask> tasks = sentTasks(2);
        assertEquals(7, tasks.get(0).priority());
        assertEquals(2, tasks.get(0).exposures());
        assertEquals(10.0, tasks.get(0).exposureSeconds());
        assertEquals(1, tasks.get(1).priority());
    }

    @Test
    public void testOnRequestedDispatchesTheRequestPlan() {
        PlanSelector plans = mock(PlanSelector.class);
        when(plans.forRequest()).thenReturn(() -> List.of(new PlannedObservation(8, 4, 15.0)));
        new TaskingService(plans, repository, publisher).onRequested(ObservationRequested.of("3901005", "(2026 XE3)", "analyst"));
        assertEquals(8, sentTasks(1).get(0).priority());
    }

    @Test
    public void testHighAsteroidGetsThreeTasks() {
        service.onAssessed(assessed(ObjectKind.ASTEROID, ThreatLevel.HIGH));
        for (ObservationTask task : sentTasks(3)) {
            assertEquals("3901001", task.objectId());
            assertEquals("(2026 XA1)", task.targetName());
            assertEquals(9, task.priority());
            assertEquals(5, task.exposures());
            assertEquals(20.0, task.exposureSeconds());
        }
        verify(repository, times(3)).save(any(TaskRecord.class));
        statuses(3).forEach(status -> assertEquals(TaskStatus.QUEUED, status.status()));
    }

    @Test
    public void testElevatedAsteroidGetsOneTask() {
        service.onAssessed(assessed(ObjectKind.ASTEROID, ThreatLevel.ELEVATED));
        ObservationTask task = sentTasks(1).get(0);
        assertEquals(5, task.priority());
        assertEquals(3, task.exposures());
        assertEquals(30.0, task.exposureSeconds());
    }

    @Test
    public void testLowAndNoneGetNoTasks() {
        service.onAssessed(assessed(ObjectKind.ASTEROID, ThreatLevel.LOW));
        service.onAssessed(assessed(ObjectKind.ASTEROID, ThreatLevel.NONE));
        sentTasks(0);
    }

    @Test
    public void testFireballGetsNoTasks() {
        service.onAssessed(assessed(ObjectKind.FIREBALL, ThreatLevel.ELEVATED));
        sentTasks(0);
        verify(repository, never()).save(any());
    }

    @Test
    public void testAlreadyPlannedObjectGetsNoTasks() {
        when(repository.existsByObjectId("3901001")).thenReturn(true);
        service.onAssessed(assessed(ObjectKind.ASTEROID, ThreatLevel.HIGH));
        sentTasks(0);
    }

    @Test
    public void testOnRequested() {
        service.onRequested(ObservationRequested.of("3901005", "(2026 XE3)", "analyst"));
        ObservationTask task = sentTasks(1).get(0);
        assertEquals("3901005", task.objectId());
        assertEquals("(2026 XE3)", task.targetName());
        assertEquals(5, task.priority());
    }

    @Test
    public void testDispatchSavesSendsThenPublishesQueued() {
        service.onRequested(ObservationRequested.of("3901005", "(2026 XE3)", "analyst"));
        ArgumentCaptor<TaskRecord> saved = ArgumentCaptor.forClass(TaskRecord.class);
        InOrder order = inOrder(repository, publisher);
        order.verify(repository).save(saved.capture());
        order.verify(publisher).sendTask(any());
        order.verify(publisher).publish(eq(Routing.TASK_STATUS), any());
        TaskRecord record = saved.getValue();
        assertEquals(TaskStatus.QUEUED, record.getStatus());
        assertEquals(3, record.getExposures());
        assertNotNull(record.getCreatedAt());
        assertEquals(record.getCreatedAt(), record.getUpdatedAt());
        assertEquals(record.getTaskId(), sentTasks(1).get(0).taskId());
        TaskStatusChanged status = statuses(1).get(0);
        assertEquals(record.getTaskId(), status.taskId());
        assertEquals("3901005", status.objectId());
        assertEquals("(2026 XE3)", status.targetName());
        assertNull(status.telescopeId());
    }

    @Test
    public void testOnStartedMarksInProgress() {
        TaskRecord task = task(TaskStatus.QUEUED);
        when(repository.findById(task.getTaskId())).thenReturn(Optional.of(task));
        service.onStarted(ObservationStarted.of(task.getTaskId(), "scope-2"));
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertEquals("scope-2", task.getTelescopeId());
        assertNotNull(task.getUpdatedAt());
        verify(repository).save(task);
        TaskStatusChanged status = statuses(1).get(0);
        assertEquals(TaskStatus.IN_PROGRESS, status.status());
        assertEquals("scope-2", status.telescopeId());
    }

    @Test
    public void testOnStartedKeepsFinishedTask() {
        TaskRecord done = task(TaskStatus.COMPLETED);
        when(repository.findById(done.getTaskId())).thenReturn(Optional.of(done));
        service.onStarted(ObservationStarted.of(done.getTaskId(), "scope-1"));
        assertEquals(TaskStatus.COMPLETED, done.getStatus());
        done.setStatus(TaskStatus.FAILED);
        service.onStarted(ObservationStarted.of(done.getTaskId(), "scope-1"));
        assertEquals(TaskStatus.FAILED, done.getStatus());
        verify(repository, never()).save(any());
        statuses(0);
    }

    @Test
    public void testOnStartedForUnknownTaskIsIgnored() {
        service.onStarted(ObservationStarted.of(UUID.randomUUID(), "scope-1"));
        verify(repository, never()).save(any());
    }

    @Test
    public void testOnCompletedSuccess() {
        TaskRecord task = task(TaskStatus.IN_PROGRESS);
        when(repository.findById(task.getTaskId())).thenReturn(Optional.of(task));
        service.onCompleted(ObservationCompleted.of(task.getTaskId(), "scope-2", 5, true, "done"));
        assertEquals(TaskStatus.COMPLETED, task.getStatus());
        assertEquals("scope-2", task.getTelescopeId());
        assertEquals(5, task.getExposuresTaken());
        assertNotNull(task.getUpdatedAt());
        verify(repository).save(task);
        assertEquals(TaskStatus.COMPLETED, statuses(1).get(0).status());
    }

    @Test
    public void testOnCompletedFailure() {
        TaskRecord task = task(TaskStatus.IN_PROGRESS);
        when(repository.findById(task.getTaskId())).thenReturn(Optional.of(task));
        service.onCompleted(ObservationCompleted.of(task.getTaskId(), "scope-1", 1, false, "fault"));
        assertEquals(TaskStatus.FAILED, task.getStatus());
        assertEquals(TaskStatus.FAILED, statuses(1).get(0).status());
    }

    @Test
    public void testOnCompletedForUnknownTaskIsIgnored() {
        service.onCompleted(ObservationCompleted.of(UUID.randomUUID(), "scope-1", 1, true, "done"));
        verify(repository, never()).save(any());
        statuses(0);
    }
}
