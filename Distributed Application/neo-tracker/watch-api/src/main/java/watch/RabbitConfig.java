package watch;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import common.messaging.MessagingConfig;
import common.messaging.Routing;

@Configuration
public class RabbitConfig {

    @Bean
    public Queue objectAssessedQueue() {
        return MessagingConfig.eventQueue("watch.object-assessed");
    }

    @Bean
    public Queue taskStatusQueue() {
        return MessagingConfig.eventQueue("watch.task-status");
    }

    @Bean
    public Queue telescopeStatusQueue() {
        return MessagingConfig.eventQueue("watch.telescope-status");
    }

    @Bean
    public Declarables bindings(TopicExchange exchange) {
        return new Declarables(
                BindingBuilder.bind(objectAssessedQueue()).to(exchange).with(Routing.OBJECT_ASSESSED),
                BindingBuilder.bind(taskStatusQueue()).to(exchange).with(Routing.TASK_STATUS),
                BindingBuilder.bind(telescopeStatusQueue()).to(exchange).with(Routing.TELESCOPE_STATUS));
    }
}
