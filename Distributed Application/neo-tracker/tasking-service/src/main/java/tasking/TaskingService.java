package tasking;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import common.events.ObjectAssessed;
import common.events.ObservationCompleted;
import common.events.ObservationRequested;
import common.events.ObservationStarted;
import common.events.TaskStatus;
import common.events.TaskStatusChanged;
import common.messaging.EventPublisher;
import common.messaging.Routing;
import tasking.planning.PlanSelector;
import tasking.planning.PlannedObservation;

@Service
public class TaskingService {

    private final PlanSelector plans;
    private final TaskRepository repository;
    private final EventPublisher publisher;

    @Autowired
    public TaskingService(TaskRepository repository, EventPublisher publisher) {
        this(new PlanSelector(), repository, publisher);
    }

    public TaskingService(PlanSelector plans, TaskRepository repository, EventPublisher publisher) {
        this.plans = plans;
        this.repository = repository;
        this.publisher = publisher;
    }

    public synchronized void onAssessed(ObjectAssessed event) {
        if (repository.existsByObjectId(event.objectId())) {
            return;
        }
        for (PlannedObservation observation : plans.forAssessment(event).plan()) {
            dispatch(event.objectId(), event.name(), observation);
        }
    }

    public synchronized void onRequested(ObservationRequested event) {
        for (PlannedObservation observation : plans.forRequest().plan()) {
            dispatch(event.objectId(), event.targetName(), observation);
        }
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

    private void dispatch(String objectId, String targetName, PlannedObservation observation) {
        TaskRecord task = new TaskRecord();
        task.setTaskId(UUID.randomUUID());
        task.setObjectId(objectId);
        task.setTargetName(targetName);
        task.setPriority(observation.priority());
        task.setExposures(observation.exposures());
        task.setExposureSeconds(observation.exposureSeconds());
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
