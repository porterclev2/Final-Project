import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import telescope.ObservationResultDtoTest;
import telescope.RabbitConfigTest;
import telescope.TaskMessageTest;
import telescope.TelescopeApplicationTest;
import telescope.TelescopeStatusDtoTest;
import telescope.TelescopeWorkerTest;

@Suite
@SelectClasses({TelescopeApplicationTest.class, TelescopeWorkerTest.class, RabbitConfigTest.class, TaskMessageTest.class,
        ObservationResultDtoTest.class, TelescopeStatusDtoTest.class})
public class CompleteUnitTest {

}
