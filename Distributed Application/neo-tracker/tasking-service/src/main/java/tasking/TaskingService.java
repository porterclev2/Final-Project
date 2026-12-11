package tasking;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import common.events.ObjectAssessed;
import common.events.ObjectKind;
import common.events.ObservationCompleted;
import common.events.ObservationRequested;
import common.events.ObservationStarted;
import common.events.TaskStatus;
import common.events.TaskStatusChanged;
import common.messaging.EventPublisher;
import common.messaging.Routing;

@Service
public class TaskingService {

    private final TaskRepository repository;
    private final EventPublisher publisher;

    public TaskingService(TaskRepository repository, EventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    public synchronized void onAssessed(ObjectAssessed event) {
        if (repository.existsByObjectId(event.objectId()) || event.kind() == ObjectKind.FIREBALL) {
            return;
        }
        switch (event.level()) {
            case HIGH -> {
                for (int i = 0; i < 3; i++) {
                    dispatch(event.objectId(), event.name(), 9, 5, 20.0);
                }
            }
            case ELEVATED -> dispatch(event.objectId(), event.name(), 5, 3, 30.0);
            default -> {
            }
        }
    }

    public synchronized void onRequested(ObservationRequested event) {
        dispatch(event.objectId(), event.targetName(), 5, 3, 30.0);
    }

    public synchronized void onStarted(ObservationStarted event) {
        repository.findById(event.taskId()).ifPresent(task -> {
            if (task.getStatus() == TaskStatus.COMPLETED || task.getStatus() == TaskStatus.FAILED) {
                return;
            }
            task.setStatus(TaskStatus.IN_PROGRESS);
            task.setTelescopeId(event.telescopeId());
            task.setUpdatedAt(Instant.now());
            repository.save(task);
            publishStatus(task);
        });
    }

    public synchronized void onCompleted(ObservationCompleted event) {
        repository.findById(event.taskId()).ifPresent(task -> {
            task.setStatus(event.success() ? TaskStatus.COMPLETED : TaskStatus.FAILED);
            task.setTelescopeId(event.telescopeId());
            task.setExposuresTaken(event.exposuresTaken());
            task.setUpdatedAt(Instant.now());
            repository.save(task);
            publishStatus(task);
        });
    }

    private void dispatch(String objectId, String targetName, int priority, int exposures, double exposureSeconds) {
        TaskRecord task = new TaskRecord();
        task.setTaskId(UUID.randomUUID());
        task.setObjectId(objectId);
        task.setTargetName(targetName);
        task.setPriority(priority);
        task.setExposures(exposures);
        task.setExposureSeconds(exposureSeconds);
        task.setStatus(TaskStatus.QUEUED);
        Instant now = Instant.now();
        task.setCreatedAt(now);
        task.setUpdatedAt(now);
        repository.save(task);
        publisher.sendTask(task.toTask());
        publishStatus(task);
    }

    private void publishStatus(TaskRecord task) {
        publisher.publish(Routing.TASK_STATUS, TaskStatusChanged.of(task.getTaskId(), task.getObjectId(), task.getTargetName(),
                task.getStatus(), task.getTelescopeId()));
    }
}
