package tasking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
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
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

public class TaskingServiceTest {

    TaskRepository repository = mock(TaskRepository.class);
    RabbitTemplate rabbit = mock(RabbitTemplate.class);
    TaskingService service = new TaskingService(repository, rabbit);

    static AssessmentDto assessment(String kind, String level) {
        return new AssessmentDto("3901001", kind, "(2026 XA1)", Instant.EPOCH, 97.25, 312455.1, level, "rule", "reason");
    }

    static TaskRecord task(String status) {
        TaskRecord task = new TaskRecord();
        task.setTaskId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        task.setObjectId("3901001");
        task.setStatus(status);
        task.setCreatedAt(Instant.parse("2026-12-10T00:00:00Z"));
        return task;
    }

    List<TaskMessage> sentTasks(int count) {
        ArgumentCaptor<Object> message = ArgumentCaptor.forClass(Object.class);
        verify(rabbit, times(count)).convertAndSend(eq("telescope.tasks"), message.capture(), any(MessagePostProcessor.class));
        return message.getAllValues().stream().map(TaskMessage.class::cast).toList();
    }

    @Test
    public void testConstructor() {
        assertNotNull(new TaskingService(repository, rabbit));
    }

    @Test
    public void testHighAsteroidGetsThreeTasks() {
        service.planFor(assessment("ASTEROID", "HIGH"));
        List<TaskMessage> tasks = sentTasks(3);
        for (TaskMessage task : tasks) {
            assertEquals("3901001", task.objectId());
            assertEquals("(2026 XA1)", task.targetName());
            assertEquals(9, task.priority());
            assertEquals(5, task.exposures());
            assertEquals(20.0, task.exposureSeconds());
        }
        verify(repository, times(3)).save(any(TaskRecord.class));
    }

    @Test
    public void testElevatedAsteroidGetsOneTask() {
        service.planFor(assessment("ASTEROID", "ELEVATED"));
        TaskMessage task = sentTasks(1).get(0);
        assertEquals(5, task.priority());
        assertEquals(3, task.exposures());
        assertEquals(30.0, task.exposureSeconds());
    }

    @Test
    public void testLowAndNoneGetNoTasks() {
        service.planFor(assessment("ASTEROID", "LOW"));
        service.planFor(assessment("ASTEROID", "NONE"));
        sentTasks(0);
    }

    @Test
    public void testFireballGetsNoTasks() {
        service.planFor(assessment("FIREBALL", "ELEVATED"));
        sentTasks(0);
        verify(repository, never()).save(any());
    }

    @Test
    public void testAlreadyPlannedObjectGetsNoTasks() {
        when(repository.existsByObjectId("3901001")).thenReturn(true);
        service.planFor(assessment("ASTEROID", "HIGH"));
        sentTasks(0);
    }

    @Test
    public void testRequestObservation() {
        service.requestObservation("3901005", "(2026 XE3)");
        TaskMessage task = sentTasks(1).get(0);
        assertEquals("3901005", task.objectId());
        assertEquals(5, task.priority());
    }

    @Test
    public void testDispatchSavesQueuedTaskAndSetsPriority() {
        service.requestObservation("3901005", "(2026 XE3)");
        ArgumentCaptor<TaskRecord> saved = ArgumentCaptor.forClass(TaskRecord.class);
        verify(repository).save(saved.capture());
        TaskRecord record = saved.getValue();
        assertEquals("QUEUED", record.getStatus());
        assertEquals("(2026 XE3)", record.getTargetName());
        assertEquals(3, record.getExposures());
        assertEquals(30.0, record.getExposureSeconds());
        assertNotNull(record.getCreatedAt());
        assertEquals(record.getCreatedAt(), record.getUpdatedAt());

        ArgumentCaptor<Object> message = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<MessagePostProcessor> processor = ArgumentCaptor.forClass(MessagePostProcessor.class);
        verify(rabbit).convertAndSend(anyString(), message.capture(), processor.capture());
        assertEquals(record.getTaskId(), ((TaskMessage) message.getValue()).taskId());
        Message amqp = processor.getValue().postProcessMessage(new Message(new byte[0], new MessageProperties()));
        assertEquals(5, amqp.getMessageProperties().getPriority());
    }

    @Test
    public void testOnResultSuccessCompletesTask() {
        TaskRecord task = task("IN_PROGRESS");
        when(repository.findById(task.getTaskId())).thenReturn(Optional.of(task));
        service.onResult(new ObservationResultDto(task.getTaskId(), "scope-2", 5, true, "done"));
        assertEquals("COMPLETED", task.getStatus());
        assertEquals("scope-2", task.getTelescopeId());
        assertEquals(5, task.getExposuresTaken());
        assertNotNull(task.getUpdatedAt());
        verify(repository).save(task);
    }

    @Test
    public void testOnResultFailureFailsTask() {
        TaskRecord task = task("IN_PROGRESS");
        when(repository.findById(task.getTaskId())).thenReturn(Optional.of(task));
        service.onResult(new ObservationResultDto(task.getTaskId(), "scope-1", 1, false, "fault"));
        assertEquals("FAILED", task.getStatus());
    }

    @Test
    public void testOnResultForUnknownTaskIsIgnored() {
        service.onResult(new ObservationResultDto(UUID.randomUUID(), "scope-1", 1, true, "done"));
        verify(repository, never()).save(any());
    }

    @Test
    public void testUpdateTelescopeStoresStatus() {
        TelescopeStatusDto status = new TelescopeStatusDto("scope-1", "PARKED", null, Instant.EPOCH);
        service.updateTelescope(status);
        assertEquals(List.of(status), List.copyOf(service.telescopes()));
        verify(repository, never()).findById(any());
    }

    @Test
    public void testUpdateTelescopeMarksTaskInProgress() {
        TaskRecord task = task("QUEUED");
        when(repository.findById(task.getTaskId())).thenReturn(Optional.of(task));
        service.updateTelescope(new TelescopeStatusDto("scope-1", "SLEWING", task.getTaskId(), Instant.EPOCH));
        assertEquals("IN_PROGRESS", task.getStatus());
        assertEquals("scope-1", task.getTelescopeId());
        verify(repository).save(task);
    }

    @Test
    public void testUpdateTelescopeKeepsFinishedTask() {
        TaskRecord task = task("COMPLETED");
        when(repository.findById(task.getTaskId())).thenReturn(Optional.of(task));
        service.updateTelescope(new TelescopeStatusDto("scope-1", "TRACKING", task.getTaskId(), Instant.EPOCH));
        assertEquals("COMPLETED", task.getStatus());
        TaskRecord failed = task("FAILED");
        when(repository.findById(failed.getTaskId())).thenReturn(Optional.of(failed));
        service.updateTelescope(new TelescopeStatusDto("scope-1", "TRACKING", failed.getTaskId(), Instant.EPOCH));
        assertEquals("FAILED", failed.getStatus());
        verify(repository, never()).save(any());
    }

    @Test
    public void testTasksFiltersAndSorts() {
        TaskRecord later = task("COMPLETED");
        later.setTaskId(UUID.randomUUID());
        later.setCreatedAt(Instant.parse("2026-12-10T01:00:00Z"));
        TaskRecord earlier = task("QUEUED");
        TaskRecord other = task("QUEUED");
        other.setTaskId(UUID.randomUUID());
        other.setObjectId("3901002");
        other.setCreatedAt(Instant.parse("2026-12-10T02:00:00Z"));
        when(repository.findAll()).thenReturn(List.of(later, other, earlier));
        assertEquals(List.of(earlier, later, other), service.tasks(null, null));
        assertEquals(List.of(earlier, other), service.tasks("QUEUED", null));
        assertEquals(List.of(earlier, later), service.tasks(null, "3901001"));
        assertTrue(service.tasks("FAILED", null).isEmpty());
    }

    @Test
    public void testTelescopesSortedById() {
        TelescopeStatusDto two = new TelescopeStatusDto("scope-2", "PARKED", null, Instant.EPOCH);
        TelescopeStatusDto one = new TelescopeStatusDto("scope-1", "EXPOSING", UUID.randomUUID(), Instant.EPOCH);
        service.updateTelescope(two);
        service.updateTelescope(new TelescopeStatusDto("scope-1", "PARKED", null, Instant.EPOCH));
        when(repository.findById(one.taskId())).thenReturn(Optional.empty());
        service.updateTelescope(one);
        assertEquals(List.of(one, two), List.copyOf(service.telescopes()));
    }
}
