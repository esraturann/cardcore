package com.cardcore.authorization;

import java.math.BigDecimal;
import java.time.Instant;

public record AuthorizationApprovedEvent(
        String eventId,
        String maskedNumber,
        BigDecimal amount,
        Instant occurredAt) {
}