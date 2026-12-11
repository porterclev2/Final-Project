package tasking.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.ObservationCompleted;
import common.messaging.EventHandler;
import tasking.TaskingService;

@Component
public class ObservationCompletedHandler extends EventHandler<ObservationCompleted> {

    private final TaskingService service;

    public ObservationCompletedHandler(TaskingService service) {
        this.service = service;
    }

    @RabbitListener(queues = "tasking.observation-completed")
    public void receive(ObservationCompleted event) {
        onEvent(event);
    }

    @Override
    protected void handle(ObservationCompleted event) {
        service.onCompleted(event);
    }
}
