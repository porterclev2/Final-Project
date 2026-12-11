package tasking.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.ObservationStarted;
import common.messaging.EventHandler;
import tasking.TaskingService;

@Component
public class ObservationStartedHandler extends EventHandler<ObservationStarted> {

    private final TaskingService service;

    public ObservationStartedHandler(TaskingService service) {
        this.service = service;
    }

    @RabbitListener(queues = "tasking.observation-started")
    public void receive(ObservationStarted event) {
        onEvent(event);
    }

    @Override
    protected void handle(ObservationStarted event) {
        service.onStarted(event);
    }
}
