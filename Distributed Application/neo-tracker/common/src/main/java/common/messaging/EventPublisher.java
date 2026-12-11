package common.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import common.events.Event;
import common.events.ObservationTask;

@Component
public class EventPublisher {

    private final RabbitTemplate rabbit;

    public EventPublisher(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void publish(String routingKey, Event event) {
        rabbit.convertAndSend(Routing.EXCHANGE, routingKey, event);
    }

    public void sendTask(ObservationTask task) {
        rabbit.convertAndSend("", Routing.TASK_QUEUE, task, message -> {
            message.getMessageProperties().setPriority(task.priority());
            return message;
        });
    }
}
