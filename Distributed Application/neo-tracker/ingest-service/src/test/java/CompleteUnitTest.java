import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import ingest.IngestApplicationTest;
import ingest.IngestServiceTest;
import ingest.RabbitConfigTest;
import ingest.messaging.PollRequestedListenerTest;

@Suite
@SelectClasses({IngestApplicationTest.class, IngestServiceTest.class, RabbitConfigTest.class, PollRequestedListenerTest.class})
public class CompleteUnitTest {

}
