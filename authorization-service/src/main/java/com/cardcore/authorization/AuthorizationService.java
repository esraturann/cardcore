package com.cardcore.authorization;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthorizationService {

    private final CardRepository cardRepository;
    private final RabbitTemplate rabbitTemplate;

    public AuthorizationService(CardRepository cardRepository, RabbitTemplate rabbitTemplate) {
        this.cardRepository = cardRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public AuthorizationResponse authorize(AuthorizationRequest request) {
        return cardRepository.findByMaskedNumber(request.maskedNumber())
                .map(card -> {
                    boolean ok = card.authorize(request.amount());
                    if (ok) {
                        rabbitTemplate.convertAndSend(
                                RabbitConfig.EXCHANGE,
                                RabbitConfig.ROUTING_KEY,
                                new AuthorizationApprovedEvent(
                                        UUID.randomUUID().toString(),
                                        request.maskedNumber(),
                                        request.amount(),
                                        Instant.now()));
                    }
                    return new AuthorizationResponse(
                            ok,
                            ok ? "APPROVED" : "INSUFFICIENT_LIMIT",
                            card.getAvailableLimit());
                })
                .orElse(new AuthorizationResponse(false, "CARD_NOT_FOUND", null));
    }
}