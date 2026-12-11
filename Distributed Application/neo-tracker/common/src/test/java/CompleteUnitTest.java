import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import common.events.ObjectAssessedTest;
import common.events.ObjectDetectedTest;
import common.events.ObjectKindTest;
import common.events.ObservationCompletedTest;
import common.events.ObservationRequestedTest;
import common.events.ObservationStartedTest;
import common.events.ObservationTaskTest;
import common.events.PollRequestedTest;
import common.events.TaskStatusChangedTest;
import common.events.TaskStatusTest;
import common.events.TelescopeModeTest;
import common.events.TelescopeStatusChangedTest;
import common.events.ThreatLevelTest;
import common.messaging.BoundedProcessedEventStoreTest;
import common.messaging.EventHandlerTest;
import common.messaging.EventPublisherTest;
import common.messaging.MessagingConfigTest;
import common.messaging.RoutingTest;

@Suite
@SelectClasses({EventHandlerTest.class, BoundedProcessedEventStoreTest.class, EventPublisherTest.class, MessagingConfigTest.class, RoutingTest.class, ObjectKindTest.class,
        ThreatLevelTest.class, TaskStatusTest.class, TelescopeModeTest.class, PollRequestedTest.class,
        ObjectDetectedTest.class, ObjectAssessedTest.class, ObservationRequestedTest.class, ObservationTaskTest.class,
        ObservationStartedTest.class, ObservationCompletedTest.class, TaskStatusChangedTest.class,
        TelescopeStatusChangedTest.class})
public class CompleteUnitTest {

}
