import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import watch.AlertRepositoryTest;
import watch.AlertTest;
import watch.ApiExceptionHandlerTest;
import watch.AssessmentDtoTest;
import watch.NotFoundExceptionTest;
import watch.ObjectDetailTest;
import watch.ObjectViewRepositoryTest;
import watch.ObjectViewTest;
import watch.ObservationAcceptedTest;
import watch.PollAcceptedTest;
import watch.PollRequestTest;
import watch.TaskDtoTest;
import watch.TelescopeDtoTest;
import watch.WatchApplicationTest;
import watch.WatchControllerTest;
import watch.WatchRuleRepositoryTest;
import watch.WatchRuleRequestTest;
import watch.WatchRuleTest;
import watch.WatchServiceTest;

@Suite
@SelectClasses({WatchApplicationTest.class, WatchControllerTest.class, WatchServiceTest.class, ApiExceptionHandlerTest.class,
        NotFoundExceptionTest.class, ObjectViewTest.class, WatchRuleTest.class, AlertTest.class, ObjectViewRepositoryTest.class,
        WatchRuleRepositoryTest.class, AlertRepositoryTest.class, PollRequestTest.class, PollAcceptedTest.class,
        ObservationAcceptedTest.class, WatchRuleRequestTest.class, ObjectDetailTest.class, AssessmentDtoTest.class,
        TaskDtoTest.class, TelescopeDtoTest.class})
public class CompleteUnitTest {

}
