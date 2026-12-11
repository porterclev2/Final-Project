package assessment.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.ObjectDetected;
import common.messaging.EventHandler;
import assessment.AssessmentService;

@Component
public class ObjectDetectedHandler extends EventHandler<ObjectDetected> {

    private final AssessmentService service;

    public ObjectDetectedHandler(AssessmentService service) {
        this.service = service;
    }

    @RabbitListener(queues = "assessment.object-detected")
    public void receive(ObjectDetected event) {
        onEvent(event);
    }

    @Override
    protected void handle(ObjectDetected event) {
        service.assess(event);
    }
}
