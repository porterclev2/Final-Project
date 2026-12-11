package common.messaging;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

public class BoundedProcessedEventStoreTest {

    @Test
    public void testConstructor() {
        assertNotNull(new BoundedProcessedEventStore(1));
        assertThrows(IllegalArgumentException.class, () -> new BoundedProcessedEventStore(0));
    }

    @Test
    public void testAddAndContains() {
        BoundedProcessedEventStore store = new BoundedProcessedEventStore(10);
        UUID id = UUID.randomUUID();
        assertFalse(store.contains(id));
        store.add(id);
        assertTrue(store.contains(id));
        assertFalse(store.contains(UUID.randomUUID()));
    }

    @Test
    public void testOldestIdIsDroppedPastCapacity() {
        BoundedProcessedEventStore store = new BoundedProcessedEventStore(2);
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        UUID third = UUID.randomUUID();
        store.add(first);
        store.add(second);
        store.add(third);
        assertFalse(store.contains(first));
        assertTrue(store.contains(second));
        assertTrue(store.contains(third));
    }

    @Test
    public void testAddingTheSameIdTwiceKeepsOneEntry() {
        BoundedProcessedEventStore store = new BoundedProcessedEventStore(2);
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        store.add(first);
        store.add(first);
        store.add(second);
        assertTrue(store.contains(first));
        assertTrue(store.contains(second));
    }
}
