import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import ingest.IngestApplicationTest;
import ingest.IngestServiceTest;
import ingest.RabbitConfigTest;
import ingest.feed.DetectedObjectTest;
import ingest.feed.FeedConfigTest;
import ingest.feed.FeedPropertiesTest;
import ingest.feed.FireballFeedAdapterTest;
import ingest.feed.FireballResponseTest;
import ingest.feed.NeoWsApproachTest;
import ingest.feed.NeoWsDiameterTest;
import ingest.feed.NeoWsDistanceTest;
import ingest.feed.NeoWsFeedAdapterTest;
import ingest.feed.NeoWsFeedResponseTest;
import ingest.feed.NeoWsObjectTest;
import ingest.feed.NeoWsRangeTest;
import ingest.feed.NeoWsVelocityTest;
import ingest.messaging.PollRequestedHandlerTest;

@Suite
@SelectClasses({IngestApplicationTest.class, IngestServiceTest.class, RabbitConfigTest.class, PollRequestedHandlerTest.class,
        DetectedObjectTest.class, FeedConfigTest.class, FeedPropertiesTest.class, FireballFeedAdapterTest.class, FireballResponseTest.class, NeoWsApproachTest.class, NeoWsDiameterTest.class, NeoWsDistanceTest.class, NeoWsFeedAdapterTest.class, NeoWsFeedResponseTest.class, NeoWsObjectTest.class, NeoWsRangeTest.class, NeoWsVelocityTest.class})
public class CompleteUnitTest {

}
