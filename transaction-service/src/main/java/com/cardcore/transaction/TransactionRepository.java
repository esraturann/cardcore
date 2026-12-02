package com.cardcore.transaction;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<PaymentTransaction, Long> {

    boolean existsByEventId(String eventId);
}