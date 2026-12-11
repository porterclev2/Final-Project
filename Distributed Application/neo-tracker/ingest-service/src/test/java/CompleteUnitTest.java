import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import ingest.DetectedObjectDtoTest;
import ingest.IngestApplicationTest;
import ingest.IngestControllerTest;
import ingest.IngestServiceTest;
import ingest.PollAcceptedTest;
import ingest.PollRequestTest;

@Suite
@SelectClasses({IngestApplicationTest.class, IngestControllerTest.class, IngestServiceTest.class, PollRequestTest.class,
        PollAcceptedTest.class, DetectedObjectDtoTest.class})
public class CompleteUnitTest {

}
