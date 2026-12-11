package assessment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

public class AssessmentServiceTest {

    static final Instant WHEN = Instant.parse("2026-12-11T06:42:00Z");

    AssessmentRepository repository = mock(AssessmentRepository.class);
    RestTemplate rest = mock(RestTemplate.class);
    AssessmentService service = service();

    AssessmentService service() {
        RestTemplateBuilder builder = mock(RestTemplateBuilder.class);
        when(builder.build()).thenReturn(rest);
        return new AssessmentService(repository, builder, "http://tasking", "http://watch");
    }

    static DetectedObjectDto asteroid(Double diameter, Double miss, boolean hazardous) {
        return new DetectedObjectDto("3901001", "ASTEROID", "(2026 XA1)", WHEN, diameter, miss, 14.2, hazardous, null);
    }

    static DetectedObjectDto fireball(Double energy) {
        return new DetectedObjectDto("FB-1", "FIREBALL", "Fireball 1", WHEN, null, null, 18.4, false, energy);
    }

    @Test
    public void testConstructor() {
        assertNotNull(service());
    }

    @Test
    public void testFireballAtLeastOneKilotonIsElevated() {
        Assessment result = service.assess(fireball(2.1));
        assertEquals("ELEVATED", result.getLevel());
        assertEquals("FireballEnergyRule", result.getRule());
        assertEquals("Impact energy of 2.1 kt is at least 1 kt", result.getReason());
    }

    @Test
    public void testFireballBelowOneKilotonIsLow() {
        Assessment result = service.assess(fireball(0.3));
        assertEquals("LOW", result.getLevel());
        assertEquals("Impact energy of 0.3 kt is below 1 kt", result.getReason());
    }

    @Test
    public void testFireballWithoutEnergyIsLow() {
        Assessment result = service.assess(fireball(null));
        assertEquals("LOW", result.getLevel());
        assertEquals("No impact energy was reported", result.getReason());
    }

    @Test
    public void testLargeAsteroidInsideOneLunarDistanceIsHigh() {
        Assessment result = service.assess(asteroid(97.25, 312455.1, true));
        assertEquals("HIGH", result.getLevel());
        assertEquals("ImpactCorridorRule", result.getRule());
        assertEquals("Passes 312455 km away, inside 1 lunar distance, and is 97 m wide", result.getReason());
    }

    @Test
    public void testSmallAsteroidInsideOneLunarDistanceIsNotHigh() {
        Assessment result = service.assess(asteroid(20.0, 312455.1, false));
        assertEquals("ELEVATED", result.getLevel());
        assertEquals("CloseApproachRule", result.getRule());
    }

    @Test
    public void testHazardousAsteroidIsElevated() {
        Assessment result = service.assess(asteroid(291.0, 5600000.0, true));
        assertEquals("ELEVATED", result.getLevel());
        assertEquals("HazardousAsteroidRule", result.getRule());
        assertEquals("NASA flags it as a potentially hazardous asteroid", result.getReason());
    }

    @Test
    public void testAsteroidInsideFiveLunarDistancesIsElevated() {
        Assessment result = service.assess(asteroid(19.9, 1250000.0, false));
        assertEquals("ELEVATED", result.getLevel());
        assertEquals("Passes 1250000 km away, inside 5 lunar distances", result.getReason());
    }

    @Test
    public void testDistantAsteroidIsNone() {
        Assessment result = service.assess(asteroid(49.15, 41000000.0, false));
        assertEquals("NONE", result.getLevel());
        assertEquals("DistantObjectRule", result.getRule());
        assertEquals("Passes 41000000 km away, farther than 0.05 AU", result.getReason());
    }

    @Test
    public void testOtherAsteroidIsLow() {
        Assessment result = service.assess(asteroid(13.15, 3800000.0, false));
        assertEquals("LOW", result.getLevel());
        assertEquals("DefaultRule", result.getRule());
        assertEquals("No other rule applies", result.getReason());
    }

    @Test
    public void testAsteroidWithoutDistanceIsLow() {
        assertEquals("LOW", service.assess(asteroid(null, null, false)).getLevel());
    }

    @Test
    public void testAssessSavesAndCopiesFields() {
        Assessment result = service.assess(asteroid(97.25, 312455.1, false));
        verify(repository).save(result);
        assertEquals("3901001", result.getObjectId());
        assertEquals("ASTEROID", result.getKind());
        assertEquals("(2026 XA1)", result.getName());
        assertEquals(WHEN, result.getApproachTime());
        assertEquals(97.25, result.getDiameterMeters());
        assertEquals(312455.1, result.getMissDistanceKm());
        assertEquals(14.2, result.getVelocityKps());
        assertNotNull(result.getAssessedAt());
    }

    @Test
    public void testAssessSendsResultToTaskingAndWatch() {
        service.assess(asteroid(97.25, 312455.1, false));
        AssessmentDto expected = new AssessmentDto("3901001", "ASTEROID", "(2026 XA1)", WHEN, 97.25, 312455.1, "HIGH",
                "ImpactCorridorRule", "Passes 312455 km away, inside 1 lunar distance, and is 97 m wide");
        verify(rest).postForEntity("http://tasking/assessments", expected, Void.class);
        verify(rest).postForEntity("http://watch/internal/assessments", expected, Void.class);
    }

    @Test
    public void testAssessFailsWhenTaskingIsDown() {
        when(rest.postForEntity(eq("http://tasking/assessments"), any(), eq(Void.class))).thenThrow(new ResourceAccessException("down"));
        assertThrows(ResourceAccessException.class, () -> service.assess(asteroid(97.25, 312455.1, false)));
    }
}
