package com.example.paymentplatform.repo;

import com.example.paymentplatform.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, String> {}
