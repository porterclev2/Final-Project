package telescope;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import common.messaging.EventPublisher;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = "spring.rabbitmq.listener.simple.auto-startup=false")
public class TelescopeApplicationTest {

    @Autowired
    ApplicationContext context;

    @Test
    public void testContextLoads() {
        assertNotNull(context.getBean(TelescopeWorker.class));
        assertNotNull(context.getBean(RabbitConfig.class));
        assertNotNull(context.getBean(EventPublisher.class));
    }

    @Test
    public void testMain() {
        assertDoesNotThrow(() -> TelescopeApplication.main(new String[] {"--server.port=0", "--spring.main.web-application-type=none",
                "--spring.rabbitmq.listener.simple.auto-startup=false"}));
    }
}
