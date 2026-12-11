import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import tasking.AssessmentDtoTest;
import tasking.ObservationRequestDtoTest;
import tasking.ObservationResultDtoTest;
import tasking.RabbitConfigTest;
import tasking.TaskMessageTest;
import tasking.TaskRecordTest;
import tasking.TaskRepositoryTest;
import tasking.TaskingApplicationTest;
import tasking.TaskingControllerTest;
import tasking.TaskingServiceTest;
import tasking.TelescopeStatusDtoTest;

@Suite
@SelectClasses({TaskingApplicationTest.class, TaskingControllerTest.class, TaskingServiceTest.class, TaskRecordTest.class,
        TaskRepositoryTest.class, RabbitConfigTest.class, AssessmentDtoTest.class, ObservationRequestDtoTest.class,
        TaskMessageTest.class, ObservationResultDtoTest.class, TelescopeStatusDtoTest.class})
public class CompleteUnitTest {

}
