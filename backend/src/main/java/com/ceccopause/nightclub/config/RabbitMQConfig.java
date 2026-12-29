package com.ceccopause.nightclub.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Topic exchange routes messages to queues by matching routing key patterns
    // (e.g. "purchase.*").
    @Bean
    TopicExchange nightclubExchange(
            @Value("${nightclub.rabbitmq.exchange}") String exchange) {
        return new TopicExchange(exchange);
    }

    // Durable queue: survives broker restarts so no messages are lost.
    // The dead-letter exchange (DLX) catches messages that fail processing
    // repeatedly.
    @Bean
    Queue purchaseConfirmedQueue(
            @Value("${nightclub.rabbitmq.queues.purchase-confirmed}") String queueName) {
        return QueueBuilder.durable(queueName)
                .deadLetterExchange(queueName + ".dlx")
                .build();
    }

    // Binding = the link between queue and exchange for a specific routing key.
    // Only messages published with key "purchase.confirmed" reach this queue.
    @Bean
    Binding purchaseConfirmedBinding(Queue purchaseConfirmedQueue,
            TopicExchange nightclubExchange,
            @Value("${nightclub.rabbitmq.routing-keys.purchase-confirmed}") String routingKey) {
        return BindingBuilder.bind(purchaseConfirmedQueue)
                .to(nightclubExchange).with(routingKey);
    }

    // Serialize/deserialize message bodies as JSON.
    @Bean
    MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    // Durable queue for ticket validation events at venue entrance.
    // No DLX needed: validation failures are non-critical and can be retried manually.
    @Bean
    Queue ticketValidatedQueue(
            @Value("${nightclub.rabbitmq.queues.ticket-validated}") String queueName) {
        return QueueBuilder.durable(queueName).build();
    }

    // Binding = the link between queue and exchange for a specific routing key.
    // Only messages published with key "ticket.validated" reach this queue.
    @Bean
    Binding ticketValidatedBinding(Queue ticketValidatedQueue,
            TopicExchange nightclubExchange,
            @Value("${nightclub.rabbitmq.routing-keys.ticket-validated}") String routingKey) {
        return BindingBuilder.bind(ticketValidatedQueue)
                .to(nightclubExchange).with(routingKey);
    }

    // Dead-letter exchange: receives messages rejected or expired from purchase.confirmed.
    // Using DirectExchange because RabbitMQ routes dead-lettered messages with the
    // original routing key ("purchase.confirmed"), which maps 1-to-1 to the DLQ.
    @Bean
    DirectExchange purchaseConfirmedDlx() {
        return new DirectExchange("purchase.confirmed.dlx");
    }

    // Dead-letter queue: holds purchase events that failed processing after all retries.
    // Messages here require manual inspection or a separate recovery flow.
    @Bean
    Queue purchaseConfirmedDlq() {
        return QueueBuilder.durable("purchase.confirmed.dlq").build();
    }

    @Bean
    Binding purchaseConfirmedDlqBinding(Queue purchaseConfirmedDlq,
            DirectExchange purchaseConfirmedDlx) {
        return BindingBuilder.bind(purchaseConfirmedDlq)
                .to(purchaseConfirmedDlx).with("purchase.confirmed");
    }

    // Override the default RabbitTemplate to use the JSON converter above.
    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
            MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}