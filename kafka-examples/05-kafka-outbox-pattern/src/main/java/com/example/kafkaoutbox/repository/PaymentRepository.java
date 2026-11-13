package com.example.kafkaoutbox.repository;
import com.example.kafkaoutbox.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PaymentRepository extends JpaRepository<Payment,String> {}
