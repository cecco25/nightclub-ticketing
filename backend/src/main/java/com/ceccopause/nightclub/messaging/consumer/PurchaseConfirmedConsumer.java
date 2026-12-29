package com.ceccopause.nightclub.messaging.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.ceccopause.nightclub.messaging.event.PurchaseConfirmedEvent;
import com.ceccopause.nightclub.service.PurchaseService;

@Component
public class PurchaseConfirmedConsumer {

    private static final Logger logger = LoggerFactory.getLogger(PurchaseConfirmedConsumer.class);

    private final PurchaseService purchaseService;

    public PurchaseConfirmedConsumer(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    // @RabbitListener subscribes to the named queue and calls this method for each
    // incoming message.
    // Spring AMQP automatically deserializes the JSON body into a
    // PurchaseConfirmedEvent record.
    // The message is acknowledged only after this method returns successfully;
    // if it throws, the message is requeued (and eventually routed to the DLQ).
    @RabbitListener(queues = "${nightclub.rabbitmq.queues.purchase-confirmed}")
    public void handlePurchaseConfirmed(PurchaseConfirmedEvent event) {
        logger.info("Received PurchaseConfirmedEvent for purchase {} (user: {})",
                event.purchaseId(), event.userEmail());
        purchaseService.markReadyWithQR(event.purchaseId());
        logger.info("QR code generated for purchase {}", event.purchaseId());
    }
}
