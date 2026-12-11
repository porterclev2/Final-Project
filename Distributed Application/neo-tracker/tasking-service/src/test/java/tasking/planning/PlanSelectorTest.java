package tasking.planning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import common.events.ObjectAssessed;
import common.events.ObjectKind;
import common.events.ThreatLevel;

public class PlanSelectorTest {

    PlanSelector selector = new PlanSelector();

    static ObjectAssessed assessed(ObjectKind kind, ThreatLevel level) {
        return ObjectAssessed.of("3901001", kind, "(2026 XA1)", Instant.EPOCH, 97.25, 312455.1, level, "rule", "reason");
    }

    @Test
    public void testConstructor() {
        assertNotNull(new PlanSelector());
    }

    @Test
    public void testHighGetsACampaignOnThreeTelescopes() {
        ObservationPlan plan = selector.forAssessment(assessed(ObjectKind.ASTEROID, ThreatLevel.HIGH));
        assertInstanceOf(CampaignObservationPlan.class, plan);
        assertEquals(3, plan.plan().size());
    }

    @Test
    public void testElevatedGetsASingleObservation() {
        assertInstanceOf(SingleObservationPlan.class, selector.forAssessment(assessed(ObjectKind.ASTEROID, ThreatLevel.ELEVATED)));
    }

    @Test
    public void testLowAndNoneGetNoObservation() {
        assertInstanceOf(NoObservationPlan.class, selector.forAssessment(assessed(ObjectKind.ASTEROID, ThreatLevel.LOW)));
        assertInstanceOf(NoObservationPlan.class, selector.forAssessment(assessed(ObjectKind.ASTEROID, ThreatLevel.NONE)));
    }

    @Test
    public void testFireballsGetNoObservationAtAnyLevel() {
        assertInstanceOf(NoObservationPlan.class, selector.forAssessment(assessed(ObjectKind.FIREBALL, ThreatLevel.HIGH)));
        assertInstanceOf(NoObservationPlan.class, selector.forAssessment(assessed(ObjectKind.FIREBALL, ThreatLevel.ELEVATED)));
    }

    @Test
    public void testForRequestIsASingleObservation() {
        assertInstanceOf(SingleObservationPlan.class, selector.forRequest());
    }
}
