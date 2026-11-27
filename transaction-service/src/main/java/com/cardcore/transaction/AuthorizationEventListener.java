package com.cardcore.transaction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AuthorizationEventListener {

    private static final Logger log = LoggerFactory.getLogger(AuthorizationEventListener.class);

    private final TransactionRepository repository;

    public AuthorizationEventListener(TransactionRepository repository) {
        this.repository = repository;
    }

    @RabbitListener(queues = "transaction.authorized")
    public void onApproved(AuthorizationApprovedEvent event) {
        repository.save(new PaymentTransaction(
                event.eventId(),
                event.maskedNumber(),
                event.amount(),
                "BOOKED"));
        log.info("İşlem kaydedildi: {} {}", event.maskedNumber(), event.amount());
    }
}