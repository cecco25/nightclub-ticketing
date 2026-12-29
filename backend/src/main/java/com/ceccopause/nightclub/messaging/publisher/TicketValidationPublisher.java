package com.ceccopause.nightclub.messaging.publisher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ceccopause.nightclub.messaging.event.TicketValidatedEvent;

@Service
public class TicketValidationPublisher {

    private static final Logger logger = LoggerFactory.getLogger(TicketValidationPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${nightclub.rabbitmq.exchange}")
    private String exchange;

    @Value("${nightclub.rabbitmq.routing-keys.ticket-validated}")
    private String ticketValidatedKey;

    public TicketValidationPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishTicketValidated(TicketValidatedEvent event) {
        logger.info("Publishing TicketValidatedEvent for purchase {}", event.purchaseId());
        rabbitTemplate.convertAndSend(exchange, ticketValidatedKey, event);
    }
}
