package com.example.kafkaidempotent.repository;
import com.example.kafkaidempotent.entity.PaymentLedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PaymentLedgerRepository extends JpaRepository<PaymentLedgerEntry,Long> {}
