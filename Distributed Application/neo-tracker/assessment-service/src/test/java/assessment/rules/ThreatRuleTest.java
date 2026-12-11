package assessment.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import common.events.ObjectDetected;
import common.events.ThreatLevel;

public class ThreatRuleTest {

    static class FixedRule extends ThreatRule {
        private final boolean applies;
        private final Verdict verdict;

        FixedRule(boolean applies, Verdict verdict) {
            this.applies = applies;
            this.verdict = verdict;
        }

        @Override
        protected boolean applies(ObjectDetected object) {
            return applies;
        }

        @Override
        protected Verdict verdict(ObjectDetected object) {
            return verdict;
        }
    }

    Verdict first = new Verdict(ThreatLevel.HIGH, "First", "first");
    Verdict second = new Verdict(ThreatLevel.LOW, "Second", "second");

    @Test
    public void testThenReturnsTheNextRule() {
        ThreatRule next = new FixedRule(true, second);
        assertSame(next, new FixedRule(false, first).then(next));
    }

    @Test
    public void testEvaluateReturnsItsOwnVerdictWhenItApplies() {
        ThreatRule head = new FixedRule(true, first);
        head.then(new FixedRule(true, second));
        assertEquals(first, head.evaluate(TestObjects.fireball(2.1)));
    }

    @Test
    public void testEvaluatePassesToTheNextRule() {
        ThreatRule head = new FixedRule(false, first);
        head.then(new FixedRule(false, first)).then(new FixedRule(true, second));
        assertEquals(second, head.evaluate(TestObjects.fireball(2.1)));
    }

    @Test
    public void testEvaluateFailsWhenNoRuleApplies() {
        ThreatRule head = new FixedRule(false, first);
        head.then(new FixedRule(false, second));
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> head.evaluate(TestObjects.fireball(2.1)));
        assertEquals("No rule applies to FB-1", e.getMessage());
    }
}
