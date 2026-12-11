package tasking;

import java.time.Instant;
import java.util.UUID;

import common.events.ObservationTask;
import common.events.TaskStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

@Entity
public class TaskRecord {

    @Id
    private UUID taskId;
    private String objectId;
    private String targetName;
    private int priority;
    private int exposures;
    private double exposureSeconds;
    @Enumerated(EnumType.STRING)
    private TaskStatus status;
    private String telescopeId;
    private int exposuresTaken;
    private Instant createdAt;
    private Instant updatedAt;

    public UUID getTaskId() {
        return taskId;
    }

    public void setTaskId(UUID taskId) {
        this.taskId = taskId;
    }

    public String getObjectId() {
        return objectId;
    }

    public void setObjectId(String objectId) {
        this.objectId = objectId;
    }

    public String getTargetName() {
        return targetName;
    }

    public void setTargetName(String targetName) {
        this.targetName = targetName;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public int getExposures() {
        return exposures;
    }

    public void setExposures(int exposures) {
        this.exposures = exposures;
    }

    public double getExposureSeconds() {
        return exposureSeconds;
    }

    public void setExposureSeconds(double exposureSeconds) {
        this.exposureSeconds = exposureSeconds;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public String getTelescopeId() {
        return telescopeId;
    }

    public void setTelescopeId(String telescopeId) {
        this.telescopeId = telescopeId;
    }

    public int getExposuresTaken() {
        return exposuresTaken;
    }

    public void setExposuresTaken(int exposuresTaken) {
        this.exposuresTaken = exposuresTaken;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public ObservationTask toTask() {
        return ObservationTask.of(taskId, objectId, targetName, priority, exposures, exposureSeconds);
    }
}
