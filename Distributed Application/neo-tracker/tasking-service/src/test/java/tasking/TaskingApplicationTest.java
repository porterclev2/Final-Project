package tasking;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import common.messaging.EventPublisher;
import tasking.messaging.ObjectAssessedListener;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {"spring.datasource.url=jdbc:h2:mem:context",
        "spring.rabbitmq.listener.simple.auto-startup=false"})
public class TaskingApplicationTest {

    @Autowired
    ApplicationContext context;

    @Test
    public void testContextLoads() {
        assertNotNull(context.getBean(TaskingService.class));
        assertNotNull(context.getBean(ObjectAssessedListener.class));
        assertNotNull(context.getBean(EventPublisher.class));
        assertNotNull(context.getBean(TaskRepository.class));
    }

    @Test
    public void testMain() {
        assertDoesNotThrow(() -> TaskingApplication.main(new String[] {"--server.port=0", "--spring.main.web-application-type=none",
                "--spring.datasource.url=jdbc:h2:mem:main", "--spring.rabbitmq.listener.simple.auto-startup=false"}));
    }
}
