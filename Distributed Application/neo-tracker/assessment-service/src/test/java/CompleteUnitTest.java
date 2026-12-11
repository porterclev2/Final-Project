import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import assessment.AssessmentApplicationTest;
import assessment.AssessmentControllerTest;
import assessment.AssessmentDtoTest;
import assessment.AssessmentRepositoryTest;
import assessment.AssessmentServiceTest;
import assessment.AssessmentTest;
import assessment.DetectedObjectDtoTest;

@Suite
@SelectClasses({AssessmentApplicationTest.class, AssessmentControllerTest.class, AssessmentServiceTest.class, AssessmentTest.class,
        AssessmentRepositoryTest.class, DetectedObjectDtoTest.class, AssessmentDtoTest.class})
public class CompleteUnitTest {

}
