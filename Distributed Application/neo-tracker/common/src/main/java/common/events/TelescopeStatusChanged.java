package common.events;

import java.time.Instant;
import java.util.UUID;

public record TelescopeStatusChanged(UUID eventId, Instant occurredAt, String telescopeId, TelescopeMode mode, UUID taskId) implements Event {

    public static TelescopeStatusChanged of(String telescopeId, TelescopeMode mode, UUID taskId) {
        return new TelescopeStatusChanged(UUID.randomUUID(), Instant.now(), telescopeId, mode, taskId);
    }
}
