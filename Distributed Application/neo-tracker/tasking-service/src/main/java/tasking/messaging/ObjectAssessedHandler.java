package tasking.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.ObjectAssessed;
import common.messaging.EventHandler;
import tasking.TaskingService;

@Component
public class ObjectAssessedHandler extends EventHandler<ObjectAssessed> {

    private final TaskingService service;

    public ObjectAssessedHandler(TaskingService service) {
        this.service = service;
    }

    @RabbitListener(queues = "tasking.object-assessed")
    public void receive(ObjectAssessed event) {
        onEvent(event);
    }

    @Override
    protected void handle(ObjectAssessed event) {
        service.onAssessed(event);
    }
}
