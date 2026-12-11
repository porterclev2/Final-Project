package common.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

public class ObservationRequestedTest {

    UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
    Instant at = Instant.parse("2026-12-10T00:00:00Z");
    ObservationRequested event = new ObservationRequested(id, at, "3901001", "(2026 XA1)", "analyst");

    @Test
    public void testAccessors() {
        assertEquals(id, event.eventId());
        assertEquals(at, event.occurredAt());
        assertEquals("3901001", event.objectId());
        assertEquals("(2026 XA1)", event.targetName());
        assertEquals("analyst", event.requestedBy());
    }

    @Test
    public void testOf() {
        ObservationRequested made = ObservationRequested.of("3901001", "(2026 XA1)", "analyst");
        assertNotNull(made.eventId());
        assertNotNull(made.occurredAt());
        assertNotEquals(ObservationRequested.of("3901001", "(2026 XA1)", "analyst").eventId(), made.eventId());
        assertEquals(new ObservationRequested(made.eventId(), made.occurredAt(), "3901001", "(2026 XA1)", "analyst"), made);
    }

    @Test
    public void testEquals() {
        assertEquals(new ObservationRequested(id, at, "3901001", "(2026 XA1)", "analyst"), event);
        assertNotEquals(new ObservationRequested(UUID.randomUUID(), at, "3901001", "(2026 XA1)", "analyst"), event);
    }

    @Test
    public void testIsEvent() {
        Event asEvent = event;
        assertEquals(id, asEvent.eventId());
    }

    @Test
    public void testToString() {
        assertEquals("ObservationRequested[eventId=00000000-0000-0000-0000-000000000001, occurredAt=2026-12-10T00:00:00Z, objectId=3901001, targetName=(2026 XA1), requestedBy=analyst]", event.toString());
    }
}
