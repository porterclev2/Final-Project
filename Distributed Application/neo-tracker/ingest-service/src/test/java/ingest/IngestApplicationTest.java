package ingest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import common.messaging.EventPublisher;
import common.messaging.MessagingConfig;
import ingest.messaging.PollRequestedListener;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = "spring.rabbitmq.listener.simple.auto-startup=false")
public class IngestApplicationTest {

    @Autowired
    ApplicationContext context;

    @Test
    public void testContextLoads() {
        assertNotNull(context.getBean(IngestService.class));
        assertNotNull(context.getBean(PollRequestedListener.class));
        assertNotNull(context.getBean(EventPublisher.class));
        assertNotNull(context.getBean(MessagingConfig.class));
    }

    @Test
    public void testMain() {
        assertDoesNotThrow(() -> IngestApplication.main(new String[] {"--server.port=0", "--spring.main.web-application-type=none",
                "--spring.rabbitmq.listener.simple.auto-startup=false"}));
    }
}
