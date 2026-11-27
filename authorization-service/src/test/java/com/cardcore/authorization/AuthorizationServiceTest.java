package com.cardcore.authorization;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthorizationServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private AuthorizationService service;

    private Card cardWithLimit(String limit) {
        Card card = new Card();
        ReflectionTestUtils.setField(card, "availableLimit", new BigDecimal(limit));
        return card;
    }

    @Test
    void approved_publishesEvent() {
        when(cardRepository.findByMaskedNumber("4543 **** **** 1234"))
                .thenReturn(Optional.of(cardWithLimit("1000.00")));

        AuthorizationResponse response = service.authorize(
                new AuthorizationRequest("4543 **** **** 1234", new BigDecimal("200.00")));

        assertTrue(response.approved());
        assertEquals("APPROVED", response.reason());
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitConfig.EXCHANGE), eq(RabbitConfig.ROUTING_KEY), any(AuthorizationApprovedEvent.class));
    }

    @Test
    void insufficientLimit_doesNotPublishEvent() {
        when(cardRepository.findByMaskedNumber("4543 **** **** 1234"))
                .thenReturn(Optional.of(cardWithLimit("100.00")));

        AuthorizationResponse response = service.authorize(
                new AuthorizationRequest("4543 **** **** 1234", new BigDecimal("500.00")));

        assertFalse(response.approved());
        assertEquals("INSUFFICIENT_LIMIT", response.reason());
        verifyNoInteractions(rabbitTemplate);
    }

    @Test
    void unknownCard_isRejected() {
        when(cardRepository.findByMaskedNumber("0000 **** **** 0000"))
                .thenReturn(Optional.empty());

        AuthorizationResponse response = service.authorize(
                new AuthorizationRequest("0000 **** **** 0000", new BigDecimal("50.00")));

        assertFalse(response.approved());
        assertEquals("CARD_NOT_FOUND", response.reason());
        verifyNoInteractions(rabbitTemplate);
    }
}