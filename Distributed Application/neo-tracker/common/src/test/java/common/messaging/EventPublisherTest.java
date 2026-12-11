package common.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import common.events.ObservationStarted;
import common.events.ObservationTask;

public class EventPublisherTest {

    RabbitTemplate rabbit = mock(RabbitTemplate.class);
    EventPublisher publisher = new EventPublisher(rabbit);

    @Test
    public void testConstructor() {
        assertNotNull(new EventPublisher(rabbit));
    }

    @Test
    public void testPublish() {
        ObservationStarted event = ObservationStarted.of(UUID.randomUUID(), "scope-1");
        publisher.publish(Routing.OBSERVATION_STARTED, event);
        verify(rabbit).convertAndSend("neo.events", "observation.started", event);
    }

    @Test
    public void testSendTaskUsesPriority() {
        ObservationTask task = ObservationTask.of(UUID.randomUUID(), "3901001", "(2026 XA1)", 9, 5, 20.0);
        publisher.sendTask(task);
        ArgumentCaptor<MessagePostProcessor> processor = ArgumentCaptor.forClass(MessagePostProcessor.class);
        verify(rabbit).convertAndSend(eq(""), eq("telescope.tasks"), eq(task), processor.capture());
        Message message = processor.getValue().postProcessMessage(new Message(new byte[0], new MessageProperties()));
        assertEquals(9, message.getMessageProperties().getPriority());
    }
}
