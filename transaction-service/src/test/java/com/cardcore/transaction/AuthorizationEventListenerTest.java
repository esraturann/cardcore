package com.cardcore.transaction;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;

class AuthorizationEventListenerTest {

    @Test
    void onApproved_kaydiVeritabaninaYazar() {
        TransactionRepository repository = mock(TransactionRepository.class);
        AuthorizationEventListener listener = new AuthorizationEventListener(repository);
        AuthorizationApprovedEvent event = mock(AuthorizationApprovedEvent.class);

        listener.onApproved(event);

        verify(repository).save(any(PaymentTransaction.class));
    }
}