package com.ram.fintech.idempotency.service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class EventDeduplicationService {
 private final JdbcTemplate jdbc;
 public EventDeduplicationService(JdbcTemplate jdbc) { this.jdbc=jdbc; }
 @Transactional
 public boolean process(String eventId,String paymentId,String eventType) {
  int inserted=jdbc.update("insert into processed_events(event_id,payment_id,event_type) values (?,?,?) on conflict(event_id) do nothing",
    eventId,paymentId,eventType);
  if(inserted==0) return false;
  jdbc.update("insert into payment_event_audit(event_id,payment_id,event_type) values (?,?,?)",
    eventId,paymentId,eventType);
  return true;
 }
}
