package watch;

import java.time.Instant;
import java.util.UUID;

import common.events.TaskStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

@Entity
public class TaskView {

    @Id
    private UUID taskId;
    private String objectId;
    private String targetName;
    @Enumerated(EnumType.STRING)
    private TaskStatus status;
    private String telescopeId;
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

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
