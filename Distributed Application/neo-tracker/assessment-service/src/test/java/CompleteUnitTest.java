import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import assessment.AssessmentApplicationTest;
import assessment.AssessmentRepositoryTest;
import assessment.AssessmentServiceTest;
import assessment.AssessmentTest;
import assessment.RabbitConfigTest;
import assessment.messaging.ObjectDetectedListenerTest;

@Suite
@SelectClasses({AssessmentApplicationTest.class, AssessmentServiceTest.class, AssessmentTest.class, AssessmentRepositoryTest.class,
        RabbitConfigTest.class, ObjectDetectedListenerTest.class})
public class CompleteUnitTest {

}
