package telescope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Queue;

public class RabbitConfigTest {

    RabbitConfig config = new RabbitConfig();

    @Test
    public void testTaskQueue() {
        Queue queue = config.taskQueue();
        assertEquals("telescope.tasks", queue.getName());
        assertTrue(queue.isDurable());
        assertEquals(10, queue.getArguments().get("x-max-priority"));
    }
}
