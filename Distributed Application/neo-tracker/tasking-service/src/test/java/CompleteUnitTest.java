import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import tasking.RabbitConfigTest;
import tasking.TaskRecordTest;
import tasking.TaskRepositoryTest;
import tasking.TaskingApplicationTest;
import tasking.TaskingServiceTest;
import tasking.messaging.ObjectAssessedListenerTest;
import tasking.messaging.ObservationCompletedListenerTest;
import tasking.messaging.ObservationRequestedListenerTest;
import tasking.messaging.ObservationStartedListenerTest;

@Suite
@SelectClasses({TaskingApplicationTest.class, TaskingServiceTest.class, TaskRecordTest.class, TaskRepositoryTest.class,
        RabbitConfigTest.class, ObjectAssessedListenerTest.class, ObservationRequestedListenerTest.class,
        ObservationStartedListenerTest.class, ObservationCompletedListenerTest.class})
public class CompleteUnitTest {

}
