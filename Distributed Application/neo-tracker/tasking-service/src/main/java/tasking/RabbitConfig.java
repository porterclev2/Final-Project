package tasking;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import common.messaging.MessagingConfig;
import common.messaging.Routing;

@Configuration
public class RabbitConfig {

    @Bean
    public Queue taskQueue() {
        return QueueBuilder.durable(Routing.TASK_QUEUE).maxPriority(10).build();
    }

    @Bean
    public Queue objectAssessedQueue() {
        return MessagingConfig.eventQueue("tasking.object-assessed");
    }

    @Bean
    public Queue observationRequestedQueue() {
        return MessagingConfig.eventQueue("tasking.observation-requested");
    }

    @Bean
    public Queue observationStartedQueue() {
        return MessagingConfig.eventQueue("tasking.observation-started");
    }

    @Bean
    public Queue observationCompletedQueue() {
        return MessagingConfig.eventQueue("tasking.observation-completed");
    }

    @Bean
    public Declarables bindings(TopicExchange exchange) {
        return new Declarables(
                BindingBuilder.bind(objectAssessedQueue()).to(exchange).with(Routing.OBJECT_ASSESSED),
                BindingBuilder.bind(observationRequestedQueue()).to(exchange).with(Routing.OBSERVATION_REQUESTED),
                BindingBuilder.bind(observationStartedQueue()).to(exchange).with(Routing.OBSERVATION_STARTED),
                BindingBuilder.bind(observationCompletedQueue()).to(exchange).with(Routing.OBSERVATION_COMPLETED));
    }
}
