package assessment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import assessment.rules.ThreatRule;
import assessment.rules.Verdict;
import common.events.ObjectAssessed;
import common.events.ObjectDetected;
import common.events.ObjectKind;
import common.events.ThreatLevel;
import common.messaging.EventPublisher;
import common.messaging.Routing;

public class AssessmentServiceTest {

    static final Instant WHEN = Instant.parse("2026-12-11T06:42:00Z");

    AssessmentRepository repository = mock(AssessmentRepository.class);
    EventPublisher publisher = mock(EventPublisher.class);
    AssessmentService service = new AssessmentService(repository, publisher);

    static ObjectDetected asteroid(Double diameter, Double miss, boolean hazardous) {
        return ObjectDetected.of("3901001", ObjectKind.ASTEROID, "(2026 XA1)", WHEN, diameter, miss, 14.2, hazardous, null);
    }

    static ObjectDetected fireball(Double energy) {
        return ObjectDetected.of("FB-1", ObjectKind.FIREBALL, "Fireball 1", WHEN, null, null, 18.4, false, energy);
    }

    @Test
    public void testConstructor() {
        assertNotNull(new AssessmentService(repository, publisher));
    }

    @Test
    public void testConstructorWithRules() {
        assertNotNull(new AssessmentService(mock(ThreatRule.class), repository, publisher));
    }

    @Test
    public void testAssessUsesTheVerdictOfTheRules() {
        ThreatRule rules = mock(ThreatRule.class);
        ObjectDetected event = fireball(2.1);
        when(rules.evaluate(event)).thenReturn(new Verdict(ThreatLevel.HIGH, "TestRule", "Because"));
        Assessment result = new AssessmentService(rules, repository, publisher).assess(event);
        assertEquals(ThreatLevel.HIGH, result.getLevel());
        assertEquals("TestRule", result.getRule());
        assertEquals("Because", result.getReason());
        assertEquals(2.1, result.getImpactEnergyKt());
    }

    @Test
    public void testDefaultConstructorUsesTheStandardChain() {
        Assessment result = service.assess(fireball(2.1));
        assertEquals(ThreatLevel.ELEVATED, result.getLevel());
        assertEquals("FireballEnergyRule", result.getRule());
        assertEquals("Impact energy of 2.1 kt is at least 1 kt", result.getReason());
    }

    @Test
    public void testAssessSavesAndCopiesFields() {
        Assessment result = service.assess(asteroid(97.25, 312455.1, false));
        verify(repository).save(result);
        assertEquals("3901001", result.getObjectId());
        assertEquals(ObjectKind.ASTEROID, result.getKind());
        assertEquals("(2026 XA1)", result.getName());
        assertEquals(WHEN, result.getApproachTime());
        assertEquals(97.25, result.getDiameterMeters());
        assertEquals(312455.1, result.getMissDistanceKm());
        assertEquals(14.2, result.getVelocityKps());
        assertNotNull(result.getAssessedAt());
    }

    @Test
    public void testAssessPublishesObjectAssessed() {
        service.assess(asteroid(97.25, 312455.1, false));
        ArgumentCaptor<ObjectAssessed> captor = ArgumentCaptor.forClass(ObjectAssessed.class);
        verify(publisher).publish(eq(Routing.OBJECT_ASSESSED), captor.capture());
        ObjectAssessed event = captor.getValue();
        assertEquals(new ObjectAssessed(event.eventId(), event.occurredAt(), "3901001", ObjectKind.ASTEROID, "(2026 XA1)", WHEN,
                97.25, 312455.1, ThreatLevel.HIGH, "ImpactCorridorRule",
                "Passes 312455 km away, inside 1 lunar distance, and is 97 m wide"), event);
    }

    @Test
    public void testAssessFailsWhenPublishFails() {
        doThrow(new IllegalStateException("broker is down")).when(publisher).publish(eq(Routing.OBJECT_ASSESSED), any());
        assertThrows(IllegalStateException.class, () -> service.assess(asteroid(97.25, 312455.1, false)));
    }
}
