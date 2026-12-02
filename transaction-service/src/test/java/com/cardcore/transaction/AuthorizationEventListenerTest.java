package com.cardcore.transaction;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthorizationEventListenerTest {

    private final AuthorizationApprovedEvent event = new AuthorizationApprovedEvent(
            "evt-1", "4543 **** **** 1234", new BigDecimal("100.00"), Instant.now());

    @Test
    void onApproved_yeniMesaj_kaydiYazar() {
        TransactionRepository repository = mock(TransactionRepository.class);
        when(repository.existsByEventId("evt-1")).thenReturn(false);
        AuthorizationEventListener listener = new AuthorizationEventListener(repository);

        listener.onApproved(event);

        verify(repository).save(any(PaymentTransaction.class));
    }

    @Test
    void onApproved_tekrarGelenMesaj_kaydiYazmaz() {
        TransactionRepository repository = mock(TransactionRepository.class);
        when(repository.existsByEventId("evt-1")).thenReturn(true);
        AuthorizationEventListener listener = new AuthorizationEventListener(repository);

        listener.onApproved(event);

        verify(repository, never()).save(any(PaymentTransaction.class));
    }
}