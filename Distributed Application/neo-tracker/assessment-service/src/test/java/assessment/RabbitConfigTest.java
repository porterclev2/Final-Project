package assessment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;

public class RabbitConfigTest {

    RabbitConfig config = new RabbitConfig();

    @Test
    public void testObjectDetectedQueue() {
        Queue queue = config.objectDetectedQueue();
        assertEquals("assessment.object-detected", queue.getName());
        assertTrue(queue.isDurable());
        assertEquals("neo.dlx", queue.getArguments().get("x-dead-letter-exchange"));
    }

    @Test
    public void testObjectDetectedBinding() {
        Binding binding = config.objectDetectedBinding(config.objectDetectedQueue(), new TopicExchange("neo.events"));
        assertEquals("assessment.object-detected", binding.getDestination());
        assertEquals("neo.events", binding.getExchange());
        assertEquals("object.detected", binding.getRoutingKey());
    }
}
