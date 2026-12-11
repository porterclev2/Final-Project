package assessment;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import common.messaging.MessagingConfig;
import common.messaging.Routing;

@Configuration
public class RabbitConfig {

    @Bean
    public Queue objectDetectedQueue() {
        return MessagingConfig.eventQueue("assessment.object-detected");
    }

    @Bean
    public Binding objectDetectedBinding(@Qualifier("objectDetectedQueue") Queue queue, TopicExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(Routing.OBJECT_DETECTED);
    }
}
