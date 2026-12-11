import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import tasking.RabbitConfigTest;
import tasking.TaskRecordTest;
import tasking.TaskRepositoryTest;
import tasking.TaskingApplicationTest;
import tasking.TaskingServiceTest;
import tasking.messaging.ObjectAssessedHandlerTest;
import tasking.messaging.ObservationCompletedHandlerTest;
import tasking.messaging.ObservationRequestedHandlerTest;
import tasking.messaging.ObservationStartedHandlerTest;

@Suite
@SelectClasses({TaskingApplicationTest.class, TaskingServiceTest.class, TaskRecordTest.class, TaskRepositoryTest.class,
        RabbitConfigTest.class, ObjectAssessedHandlerTest.class, ObservationRequestedHandlerTest.class,
        ObservationStartedHandlerTest.class, ObservationCompletedHandlerTest.class})
public class CompleteUnitTest {

}
