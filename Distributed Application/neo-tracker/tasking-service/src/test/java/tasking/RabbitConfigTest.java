package tasking;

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
    public void testTaskQueue() {
        Queue queue = config.taskQueue();
        assertEquals("telescope.tasks", queue.getName());
        assertTrue(queue.isDurable());
        assertEquals(10, queue.getArguments().get("x-max-priority"));
    }

    @Test
    public void testObjectAssessedQueue() {
        assertEventQueue("tasking.object-assessed", config.objectAssessedQueue());
    }

    @Test
    public void testObservationRequestedQueue() {
        assertEventQueue("tasking.observation-requested", config.observationRequestedQueue());
    }

    @Test
    public void testObservationStartedQueue() {
        assertEventQueue("tasking.observation-started", config.observationStartedQueue());
    }

    @Test
    public void testObservationCompletedQueue() {
        assertEventQueue("tasking.observation-completed", config.observationCompletedQueue());
    }

    @Test
    public void testBindings() {
        List<Binding> bindings = config.bindings(new TopicExchange("neo.events")).getDeclarablesByType(Binding.class);
        Map<String, String> keys = bindings.stream().collect(Collectors.toMap(Binding::getDestination, Binding::getRoutingKey));
        assertEquals(Map.of("tasking.object-assessed", "object.assessed", "tasking.observation-requested", "observation.requested",
                "tasking.observation-started", "observation.started", "tasking.observation-completed", "observation.completed"), keys);
        assertTrue(bindings.stream().allMatch(b -> b.getExchange().equals("neo.events")));
    }
}
