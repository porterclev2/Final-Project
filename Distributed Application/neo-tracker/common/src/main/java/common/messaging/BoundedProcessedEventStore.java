package common.messaging;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public class BoundedProcessedEventStore implements ProcessedEventStore {

    private final int capacity;
    private final Set<UUID> ids = new LinkedHashSet<>();

    public BoundedProcessedEventStore(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }
        this.capacity = capacity;
    }

    @Override
    public synchronized boolean contains(UUID eventId) {
        return ids.contains(eventId);
    }

    @Override
    public synchronized void add(UUID eventId) {
        ids.add(eventId);
        if (ids.size() > capacity) {
            Iterator<UUID> oldest = ids.iterator();
            oldest.next();
            oldest.remove();
        }
    }
}
