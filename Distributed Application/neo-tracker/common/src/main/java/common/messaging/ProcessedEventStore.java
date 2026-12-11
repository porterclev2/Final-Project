package common.messaging;

import java.util.UUID;

public interface ProcessedEventStore {

    boolean contains(UUID eventId);

    void add(UUID eventId);
}
