package com.example.paymentplatform.repo;

import com.example.paymentplatform.domain.PaymentLedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentLedgerRepository extends JpaRepository<PaymentLedgerEntry, Long> {
    List<PaymentLedgerEntry> findAllByOrderByPostedAtDesc();
}
