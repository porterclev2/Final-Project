package common.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class RoutingTest {

    @Test
    public void testExchangesAndQueues() {
        assertEquals("neo.events", Routing.EXCHANGE);
        assertEquals("neo.dlx", Routing.DEAD_LETTER_EXCHANGE);
        assertEquals("telescope.tasks", Routing.TASK_QUEUE);
    }

    @Test
    public void testRoutingKeys() {
        assertEquals("poll.requested", Routing.POLL_REQUESTED);
        assertEquals("object.detected", Routing.OBJECT_DETECTED);
        assertEquals("object.assessed", Routing.OBJECT_ASSESSED);
        assertEquals("observation.requested", Routing.OBSERVATION_REQUESTED);
        assertEquals("observation.started", Routing.OBSERVATION_STARTED);
        assertEquals("observation.completed", Routing.OBSERVATION_COMPLETED);
        assertEquals("task.status", Routing.TASK_STATUS);
        assertEquals("telescope.status", Routing.TELESCOPE_STATUS);
    }
}
