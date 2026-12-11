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
import tasking.planning.CampaignObservationPlanTest;
import tasking.planning.NoObservationPlanTest;
import tasking.planning.PlanSelectorTest;
import tasking.planning.PlannedObservationTest;
import tasking.planning.SingleObservationPlanTest;

@Suite
@SelectClasses({TaskingApplicationTest.class, TaskingServiceTest.class, TaskRecordTest.class, TaskRepositoryTest.class,
        RabbitConfigTest.class, ObjectAssessedHandlerTest.class, ObservationRequestedHandlerTest.class,
        ObservationStartedHandlerTest.class, ObservationCompletedHandlerTest.class,
        CampaignObservationPlanTest.class, NoObservationPlanTest.class, PlanSelectorTest.class, PlannedObservationTest.class, SingleObservationPlanTest.class})
public class CompleteUnitTest {

}
