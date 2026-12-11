package common.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

public class TaskStatusChangedTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    Instant at = Instant.parse("2026-12-10T00:00:00Z");
    TaskStatusChanged event = new TaskStatusChanged(id, at, UUID.fromString("00000000-0000-0000-0000-000000000002"), "3901001", "(2026 XA1)", TaskStatus.QUEUED, "scope-1");

    @Test
    public void testAccessors() {
        assertEquals(id, event.eventId());
        assertEquals(at, event.occurredAt());
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000002"), event.taskId());
        assertEquals("3901001", event.objectId());
        assertEquals("(2026 XA1)", event.targetName());
        assertEquals(TaskStatus.QUEUED, event.status());
        assertEquals("scope-1", event.telescopeId());
    }

    @Test
    public void testOf() {
        TaskStatusChanged made = TaskStatusChanged.of(UUID.fromString("00000000-0000-0000-0000-000000000002"), "3901001", "(2026 XA1)", TaskStatus.QUEUED, "scope-1");
        assertNotNull(made.eventId());
        assertNotNull(made.occurredAt());
        assertNotEquals(TaskStatusChanged.of(UUID.fromString("00000000-0000-0000-0000-000000000002"), "3901001", "(2026 XA1)", TaskStatus.QUEUED, "scope-1").eventId(), made.eventId());
        assertEquals(new TaskStatusChanged(made.eventId(), made.occurredAt(), UUID.fromString("00000000-0000-0000-0000-000000000002"), "3901001", "(2026 XA1)", TaskStatus.QUEUED, "scope-1"), made);
    }

    @Test
    public void testEquals() {
        assertEquals(new TaskStatusChanged(id, at, UUID.fromString("00000000-0000-0000-0000-000000000002"), "3901001", "(2026 XA1)", TaskStatus.QUEUED, "scope-1"), event);
        assertNotEquals(new TaskStatusChanged(UUID.randomUUID(), at, UUID.fromString("00000000-0000-0000-0000-000000000002"), "3901001", "(2026 XA1)", TaskStatus.QUEUED, "scope-1"), event);
    }

    @Test
    public void testIsEvent() {
        Event asEvent = event;
        assertEquals(id, asEvent.eventId());
    }

    @Test
    public void testToString() {
        assertEquals("TaskStatusChanged[eventId=00000000-0000-0000-0000-000000000001, occurredAt=2026-12-10T00:00:00Z, taskId=00000000-0000-0000-0000-000000000002, objectId=3901001, targetName=(2026 XA1), status=QUEUED, telescopeId=scope-1]", event.toString());
    }
}
