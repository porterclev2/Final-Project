package watch;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import common.messaging.EventPublisher;
import watch.messaging.TaskStatusListener;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {"spring.datasource.url=jdbc:h2:mem:context",
        "spring.rabbitmq.listener.simple.auto-startup=false"})
public class WatchApplicationTest {

    @Autowired
    ApplicationContext context;

    @Test
    public void testContextLoads() {
        assertNotNull(context.getBean(WatchService.class));
        assertNotNull(context.getBean(WatchController.class));
        assertNotNull(context.getBean(ApiExceptionHandler.class));
        assertNotNull(context.getBean(TaskStatusListener.class));
        assertNotNull(context.getBean(EventPublisher.class));
    }

    @Test
    public void testMain() {
        assertDoesNotThrow(() -> WatchApplication.main(new String[] {"--server.port=0", "--spring.main.web-application-type=none",
                "--spring.datasource.url=jdbc:h2:mem:main",
                "--spring.rabbitmq.listener.simple.auto-startup=false"}));
    }
}
