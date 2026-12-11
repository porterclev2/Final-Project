package watch;

import java.time.Instant;
import java.util.UUID;

import common.events.TelescopeMode;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

@Entity
public class TelescopeView {

    @Id
    private String telescopeId;
    @Enumerated(EnumType.STRING)
    private TelescopeMode mode;
    private UUID taskId;
    private Instant updatedAt;

    public String getTelescopeId() {
        return telescopeId;
    }

    public void setTelescopeId(String telescopeId) {
        this.telescopeId = telescopeId;
    }

    public TelescopeMode getMode() {
        return mode;
    }

    public void setMode(TelescopeMode mode) {
        this.mode = mode;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public void setTaskId(UUID taskId) {
        this.taskId = taskId;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
