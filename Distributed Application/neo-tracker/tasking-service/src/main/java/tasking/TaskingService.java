package tasking;

import java.time.Instant;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class TaskingService {

    private final TaskRepository repository;
    private final RabbitTemplate rabbit;
    private final Map<String, TelescopeStatusDto> telescopes = new ConcurrentHashMap<>();

    public TaskingService(TaskRepository repository, RabbitTemplate rabbit) {
        this.repository = repository;
        this.rabbit = rabbit;
    }

    public synchronized void planFor(AssessmentDto dto) {
        if (repository.existsByObjectId(dto.objectId()) || "FIREBALL".equals(dto.kind())) {
            return;
        }
        switch (dto.level()) {
            case "HIGH" -> {
                for (int i = 0; i < 3; i++) {
                    dispatch(dto.objectId(), dto.name(), 9, 5, 20.0);
                }
            }
            case "ELEVATED" -> dispatch(dto.objectId(), dto.name(), 5, 3, 30.0);
            default -> {
            }
        }
    }

    public void requestObservation(String objectId, String targetName) {
        dispatch(objectId, targetName, 5, 3, 30.0);
    }

    @RabbitListener(queues = "telescope.results")
    public synchronized void onResult(ObservationResultDto result) {
        repository.findById(result.taskId()).ifPresent(task -> {
            task.setStatus(result.success() ? "COMPLETED" : "FAILED");
            task.setTelescopeId(result.telescopeId());
            task.setExposuresTaken(result.exposuresTaken());
            task.setUpdatedAt(Instant.now());
            repository.save(task);
        });
    }

    public synchronized void updateTelescope(TelescopeStatusDto status) {
        telescopes.put(status.telescopeId(), status);
        if (status.taskId() == null) {
            return;
        }
        repository.findById(status.taskId()).ifPresent(task -> {
            if (task.getStatus().equals("COMPLETED") || task.getStatus().equals("FAILED")) {
                return;
            }
            task.setStatus("IN_PROGRESS");
            task.setTelescopeId(status.telescopeId());
            task.setUpdatedAt(Instant.now());
            repository.save(task);
        });
    }

    public List<TaskRecord> tasks(String status, String objectId) {
        return repository.findAll().stream()
                .filter(task -> status == null || task.getStatus().equals(status))
                .filter(task -> objectId == null || task.getObjectId().equals(objectId))
                .sorted(Comparator.comparing(TaskRecord::getCreatedAt))
                .toList();
    }

    public Collection<TelescopeStatusDto> telescopes() {
        return telescopes.values().stream().sorted(Comparator.comparing(TelescopeStatusDto::telescopeId)).toList();
    }

    private void dispatch(String objectId, String targetName, int priority, int exposures, double exposureSeconds) {
        TaskRecord task = new TaskRecord();
        task.setTaskId(UUID.randomUUID());
        task.setObjectId(objectId);
        task.setTargetName(targetName);
        task.setPriority(priority);
        task.setExposures(exposures);
        task.setExposureSeconds(exposureSeconds);
        task.setStatus("QUEUED");
        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(task.getCreatedAt());
        repository.save(task);
        rabbit.convertAndSend("telescope.tasks",
                new TaskMessage(task.getTaskId(), objectId, targetName, priority, exposures, exposureSeconds), message -> {
                    message.getMessageProperties().setPriority(priority);
                    return message;
                });
    }
}
