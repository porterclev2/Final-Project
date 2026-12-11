package common.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

public class MessagingConfigTest {

    MessagingConfig config = new MessagingConfig();

    @Test
    public void testExchange() {
        assertEquals("neo.events", config.exchange().getName());
        assertTrue(config.exchange().isDurable());
    }

    @Test
    public void testDeadLetterExchange() {
        assertEquals("neo.dlx", config.deadLetterExchange().getName());
        assertTrue(config.deadLetterExchange().isDurable());
    }

    @Test
    public void testDeadLetterQueue() {
        assertEquals("neo.dead-letter", config.deadLetterQueue().getName());
        assertTrue(config.deadLetterQueue().isDurable());
    }

    @Test
    public void testDeadLetterBinding() {
        Binding binding = config.deadLetterBinding();
        assertEquals("neo.dlx", binding.getExchange());
        assertEquals("neo.dead-letter", binding.getDestination());
        assertEquals("neo.dead-letter", binding.getRoutingKey());
    }

    @Test
    public void testMessageConverter() {
        assertInstanceOf(Jackson2JsonMessageConverter.class, config.messageConverter());
    }

    @Test
    public void testEventQueue() {
        Queue queue = MessagingConfig.eventQueue("watch.task-status");
        assertEquals("watch.task-status", queue.getName());
        assertTrue(queue.isDurable());
        assertEquals("neo.dlx", queue.getArguments().get("x-dead-letter-exchange"));
        assertEquals("neo.dead-letter", queue.getArguments().get("x-dead-letter-routing-key"));
    }
}
