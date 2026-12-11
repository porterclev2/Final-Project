package watch.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.ObjectAssessed;
import common.messaging.EventHandler;
import watch.WatchService;

@Component
public class ObjectAssessedHandler extends EventHandler<ObjectAssessed> {

    private final WatchService service;

    public ObjectAssessedHandler(WatchService service) {
        this.service = service;
    }

    @RabbitListener(queues = "watch.object-assessed")
    public void receive(ObjectAssessed event) {
        onEvent(event);
    }

    @Override
    protected void handle(ObjectAssessed event) {
        service.recordAssessment(event);
    }
}
