
package com.cardcore.authorization;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CardTest {

    private Card cardWithLimit(String limit) {
        Card card = new Card();
        ReflectionTestUtils.setField(card, "availableLimit", new BigDecimal(limit));
        return card;
    }

    @Test
    void authorize_reducesLimit_whenEnough() {
        Card card = cardWithLimit("1000.00");

        boolean result = card.authorize(new BigDecimal("400.00"));

        assertTrue(result);
        assertEquals(0, new BigDecimal("600.00").compareTo(card.getAvailableLimit()));
    }

    @Test
    void authorize_rejects_whenNotEnough() {
        Card card = cardWithLimit("100.00");

        boolean result = card.authorize(new BigDecimal("500.00"));

        assertFalse(result);
        assertEquals(0, new BigDecimal("100.00").compareTo(card.getAvailableLimit()));
    }

    @Test
    void authorize_allows_exactLimit() {
        Card card = cardWithLimit("250.00");

        assertTrue(card.authorize(new BigDecimal("250.00")));
        assertEquals(0, BigDecimal.ZERO.compareTo(card.getAvailableLimit()));
    }
}