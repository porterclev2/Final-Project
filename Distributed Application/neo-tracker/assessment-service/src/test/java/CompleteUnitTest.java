import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import assessment.AssessmentApplicationTest;
import assessment.AssessmentRepositoryTest;
import assessment.AssessmentServiceTest;
import assessment.AssessmentTest;
import assessment.RabbitConfigTest;
import assessment.messaging.ObjectDetectedHandlerTest;
import assessment.rules.CloseApproachRuleTest;
import assessment.rules.DefaultRuleTest;
import assessment.rules.DistantObjectRuleTest;
import assessment.rules.FireballEnergyRuleTest;
import assessment.rules.HazardousAsteroidRuleTest;
import assessment.rules.ImpactCorridorRuleTest;
import assessment.rules.ThreatRuleTest;
import assessment.rules.ThreatRulesTest;
import assessment.rules.VerdictTest;

@Suite
@SelectClasses({AssessmentApplicationTest.class, AssessmentServiceTest.class, AssessmentTest.class, AssessmentRepositoryTest.class,
        RabbitConfigTest.class, ObjectDetectedHandlerTest.class,
        CloseApproachRuleTest.class, DefaultRuleTest.class, DistantObjectRuleTest.class, FireballEnergyRuleTest.class, HazardousAsteroidRuleTest.class, ImpactCorridorRuleTest.class, ThreatRuleTest.class, ThreatRulesTest.class, VerdictTest.class})
public class CompleteUnitTest {

}
