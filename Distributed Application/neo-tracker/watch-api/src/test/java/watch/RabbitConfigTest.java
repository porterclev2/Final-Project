package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;

public class RabbitConfigTest {

    RabbitConfig config = new RabbitConfig();

    static void assertEventQueue(String name, Queue queue) {
        assertEquals(name, queue.getName());
        assertTrue(queue.isDurable());
        assertEquals("neo.dlx", queue.getArguments().get("x-dead-letter-exchange"));
    }

    @Test
    public void testObjectAssessedQueue() {
        assertEventQueue("watch.object-assessed", config.objectAssessedQueue());
    }

    @Test
    public void testTaskStatusQueue() {
        assertEventQueue("watch.task-status", config.taskStatusQueue());
    }

    @Test
    public void testTelescopeStatusQueue() {
        assertEventQueue("watch.telescope-status", config.telescopeStatusQueue());
    }

    @Test
    public void testBindings() {
        List<Binding> bindings = config.bindings(new TopicExchange("neo.events")).getDeclarablesByType(Binding.class);
        Map<String, String> keys = bindings.stream().collect(Collectors.toMap(Binding::getDestination, Binding::getRoutingKey));
        assertEquals(Map.of("watch.object-assessed", "object.assessed", "watch.task-status", "task.status",
                "watch.telescope-status", "telescope.status"), keys);
        assertTrue(bindings.stream().allMatch(b -> b.getExchange().equals("neo.events")));
    }
}
