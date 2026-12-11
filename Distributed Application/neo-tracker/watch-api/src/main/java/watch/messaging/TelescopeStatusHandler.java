package watch.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.TelescopeStatusChanged;
import common.messaging.EventHandler;
import watch.WatchService;

@Component
public class TelescopeStatusHandler extends EventHandler<TelescopeStatusChanged> {

    private final WatchService service;

    public TelescopeStatusHandler(WatchService service) {
        this.service = service;
    }

    @RabbitListener(queues = "watch.telescope-status")
    public void receive(TelescopeStatusChanged event) {
        onEvent(event);
    }

    @Override
    protected void handle(TelescopeStatusChanged event) {
        service.recordTelescope(event);
    }
}
