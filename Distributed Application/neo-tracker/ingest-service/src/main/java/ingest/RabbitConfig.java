package ingest;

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
    public Queue pollRequestedQueue() {
        return MessagingConfig.eventQueue("ingest.poll-requested");
    }

    @Bean
    public Binding pollRequestedBinding(@Qualifier("pollRequestedQueue") Queue queue, TopicExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(Routing.POLL_REQUESTED);
    }
}
