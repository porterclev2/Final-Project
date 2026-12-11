package tasking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

public class RabbitConfigTest {

    RabbitConfig config = new RabbitConfig();

    @Test
    public void testTaskQueue() {
        Queue queue = config.taskQueue();
        assertEquals("telescope.tasks", queue.getName());
        assertTrue(queue.isDurable());
        assertEquals(10, queue.getArguments().get("x-max-priority"));
    }

    @Test
    public void testResultQueue() {
        Queue queue = config.resultQueue();
        assertEquals("telescope.results", queue.getName());
        assertTrue(queue.isDurable());
    }

    @Test
    public void testMessageConverter() {
        assertInstanceOf(Jackson2JsonMessageConverter.class, config.messageConverter());
    }
}
