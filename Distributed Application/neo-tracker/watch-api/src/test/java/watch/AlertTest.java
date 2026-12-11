package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import common.events.ThreatLevel;

public class AlertTest {

    Alert alert = new Alert();

    @Test
    public void testConstructor() {
        assertNull(alert.getId());
        assertNull(alert.getRuleId());
        assertNull(alert.getOwner());
        assertNull(alert.getObjectId());
        assertNull(alert.getObjectName());
        assertNull(alert.getLevel());
        assertNull(alert.getCreatedAt());
    }

    @Test
    public void testId() {
        alert.setId(7L);
        assertEquals(7L, alert.getId());
    }

    @Test
    public void testRuleId() {
        alert.setRuleId(7L);
        assertEquals(7L, alert.getRuleId());
    }

    @Test
    public void testOwner() {
        alert.setOwner("Jade");
        assertEquals("Jade", alert.getOwner());
    }

    @Test
    public void testObjectId() {
        alert.setObjectId("3901001");
        assertEquals("3901001", alert.getObjectId());
    }

    @Test
    public void testObjectName() {
        alert.setObjectName("(2026 XA1)");
        assertEquals("(2026 XA1)", alert.getObjectName());
    }

    @Test
    public void testLevel() {
        alert.setLevel(ThreatLevel.HIGH);
        assertEquals(ThreatLevel.HIGH, alert.getLevel());
    }

    @Test
    public void testCreatedAt() {
        alert.setCreatedAt(Instant.parse("2026-12-11T06:42:00Z"));
        assertEquals(Instant.parse("2026-12-11T06:42:00Z"), alert.getCreatedAt());
    }
}
