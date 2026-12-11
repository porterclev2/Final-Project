package tasking.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.ObservationRequested;
import common.messaging.EventHandler;
import tasking.TaskingService;

@Component
public class ObservationRequestedHandler extends EventHandler<ObservationRequested> {

    private final TaskingService service;

    public ObservationRequestedHandler(TaskingService service) {
        this.service = service;
    }

    @RabbitListener(queues = "tasking.observation-requested")
    public void receive(ObservationRequested event) {
        onEvent(event);
    }

    @Override
    protected void handle(ObservationRequested event) {
        service.onRequested(event);
    }
}
