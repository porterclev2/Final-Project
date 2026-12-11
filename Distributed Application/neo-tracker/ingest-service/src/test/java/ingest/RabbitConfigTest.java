package ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;

public class RabbitConfigTest {

    RabbitConfig config = new RabbitConfig();

    @Test
    public void testPollRequestedQueue() {
        Queue queue = config.pollRequestedQueue();
        assertEquals("ingest.poll-requested", queue.getName());
        assertTrue(queue.isDurable());
        assertEquals("neo.dlx", queue.getArguments().get("x-dead-letter-exchange"));
    }

    @Test
    public void testPollRequestedBinding() {
        Binding binding = config.pollRequestedBinding(config.pollRequestedQueue(), new TopicExchange("neo.events"));
        assertEquals("ingest.poll-requested", binding.getDestination());
        assertEquals("neo.events", binding.getExchange());
        assertEquals("poll.requested", binding.getRoutingKey());
    }
}
