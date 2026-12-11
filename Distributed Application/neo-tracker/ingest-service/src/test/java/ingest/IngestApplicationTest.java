package ingest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class IngestApplicationTest {

    @Autowired
    ApplicationContext context;

    @Test
    public void testContextLoads() {
        assertNotNull(context.getBean(IngestService.class));
        assertNotNull(context.getBean(IngestController.class));
    }

    @Test
    public void testMain() {
        assertDoesNotThrow(() -> IngestApplication.main(new String[] {"--server.port=0", "--spring.main.web-application-type=none"}));
    }
}
