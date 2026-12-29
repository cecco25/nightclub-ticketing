package com.ceccopause.nightclub.messaging.publisher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ceccopause.nightclub.messaging.event.PurchaseConfirmedEvent;

@Service
public class PurchaseEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(PurchaseEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${nightclub.rabbitmq.exchange}")
    private String exchange;

    @Value("${nightclub.rabbitmq.routing-keys.purchase-confirmed}")
    private String purchaseConfirmedKey;

    public PurchaseEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishPurchaseConfirmed(PurchaseConfirmedEvent event) {
        logger.info("Publishing PurchaseConfirmedEvent for purchase {}", event.purchaseId());
        rabbitTemplate.convertAndSend(exchange, purchaseConfirmedKey, event);
    }
}
