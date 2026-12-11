import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import telescope.RabbitConfigTest;
import telescope.TelescopeApplicationTest;
import telescope.TelescopeWorkerTest;

@Suite
@SelectClasses({TelescopeApplicationTest.class, TelescopeWorkerTest.class, RabbitConfigTest.class})
public class CompleteUnitTest {

}
