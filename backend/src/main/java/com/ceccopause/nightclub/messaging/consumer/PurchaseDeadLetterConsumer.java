package com.ceccopause.nightclub.messaging.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.ceccopause.nightclub.messaging.event.PurchaseConfirmedEvent;

@Component
public class PurchaseDeadLetterConsumer {

    private static final Logger logger = LoggerFactory.getLogger(PurchaseDeadLetterConsumer.class);

    // Consumes messages that exhausted retries in the purchase.confirmed queue.
    // These messages were routed here automatically by RabbitMQ via the DLX.
    // In production this would trigger an alert or a manual recovery workflow.
    @RabbitListener(queues = "purchase.confirmed.dlq")
    public void handleDeadLetter(PurchaseConfirmedEvent event) {
        logger.warn("Dead letter — purchase {} failed processing after retries. Manual intervention required.",
                event.purchaseId());
    }
}
