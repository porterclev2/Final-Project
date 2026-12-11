import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import watch.AlertRepositoryTest;
import watch.AlertTest;
import watch.ApiExceptionHandlerTest;
import watch.NotFoundExceptionTest;
import watch.ObjectDetailTest;
import watch.ObjectViewRepositoryTest;
import watch.ObjectViewTest;
import watch.ObservationAcceptedTest;
import watch.PollAcceptedTest;
import watch.PollRequestTest;
import watch.RabbitConfigTest;
import watch.TaskViewRepositoryTest;
import watch.TaskViewTest;
import watch.TelescopeViewRepositoryTest;
import watch.TelescopeViewTest;
import watch.WatchApplicationTest;
import watch.WatchControllerTest;
import watch.WatchRuleRepositoryTest;
import watch.WatchRuleRequestTest;
import watch.WatchRuleTest;
import watch.WatchServiceTest;
import watch.messaging.ObjectAssessedHandlerTest;
import watch.messaging.TaskStatusHandlerTest;
import watch.messaging.TelescopeStatusHandlerTest;

@Suite
@SelectClasses({WatchApplicationTest.class, WatchControllerTest.class, WatchServiceTest.class, ApiExceptionHandlerTest.class,
        NotFoundExceptionTest.class, ObjectViewTest.class, WatchRuleTest.class, AlertTest.class, TaskViewTest.class,
        TelescopeViewTest.class, ObjectViewRepositoryTest.class, WatchRuleRepositoryTest.class, AlertRepositoryTest.class,
        TaskViewRepositoryTest.class, TelescopeViewRepositoryTest.class, RabbitConfigTest.class, PollRequestTest.class,
        PollAcceptedTest.class, ObservationAcceptedTest.class, WatchRuleRequestTest.class, ObjectDetailTest.class,
        ObjectAssessedHandlerTest.class, TaskStatusHandlerTest.class, TelescopeStatusHandlerTest.class})
public class CompleteUnitTest {

}
