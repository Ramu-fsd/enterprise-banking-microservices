package com.example.kafkaidempotent.repository;
import com.example.kafkaidempotent.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent,String> {}
