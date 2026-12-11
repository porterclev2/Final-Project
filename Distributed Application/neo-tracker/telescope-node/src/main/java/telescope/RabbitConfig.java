package telescope;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import common.messaging.Routing;

@Configuration
public class RabbitConfig {

    @Bean
    public Queue taskQueue() {
        return QueueBuilder.durable(Routing.TASK_QUEUE).maxPriority(10).build();
    }
}
