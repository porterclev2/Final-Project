import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import ingest.IngestApplicationTest;
import ingest.IngestServiceTest;
import ingest.RabbitConfigTest;
import ingest.messaging.PollRequestedHandlerTest;

@Suite
@SelectClasses({IngestApplicationTest.class, IngestServiceTest.class, RabbitConfigTest.class, PollRequestedHandlerTest.class})
public class CompleteUnitTest {

}
