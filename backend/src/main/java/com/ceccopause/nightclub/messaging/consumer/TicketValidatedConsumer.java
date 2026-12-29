package com.ceccopause.nightclub.messaging.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.ceccopause.nightclub.messaging.event.TicketValidatedEvent;
import com.ceccopause.nightclub.service.PurchaseService;

@Component
public class TicketValidatedConsumer {

    private static final Logger logger = LoggerFactory.getLogger(TicketValidatedConsumer.class);

    private final PurchaseService purchaseService;

    public TicketValidatedConsumer(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    // @RabbitListener subscribes to the named queue and calls this method for each
    // incoming message. Spring AMQP deserializes the JSON body into a
    // TicketValidatedEvent record. Message is acknowledged only on success.
    @RabbitListener(queues = "${nightclub.rabbitmq.queues.ticket-validated}")
    public void handleTicketValidated(TicketValidatedEvent event) {
        logger.info("Received TicketValidatedEvent for purchase {} — event: {}",
                event.purchaseId(), event.eventName());
        purchaseService.markValidated(event.purchaseId());
    }
}
