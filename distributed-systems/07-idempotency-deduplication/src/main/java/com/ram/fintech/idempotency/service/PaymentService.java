package com.ram.fintech.idempotency.service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ram.fintech.idempotency.api.PaymentController.CreatePaymentRequest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;

@Service
public class PaymentService {
 private final JdbcTemplate jdbc;
 private final ObjectMapper mapper;
 public PaymentService(JdbcTemplate jdbc, ObjectMapper mapper) { this.jdbc=jdbc; this.mapper=mapper; }

 public Result create(String key, CreatePaymentRequest request) {
  String hash = hash(request);
  try { return createInTransaction(key, hash, request); }
  catch (DuplicateKeyException ex) { return replayOrConflict(key, hash); }
 }

 @Transactional
 protected Result createInTransaction(String key, String hash, CreatePaymentRequest request) {
  var existing = jdbc.query("select request_hash, response_body::text, http_status from idempotency_keys where idempotency_key=?",
    (rs,n) -> new Stored(rs.getString(1),rs.getString(2),rs.getInt(3)), key);
  if (!existing.isEmpty()) return replay(existing.get(0), hash);

  String paymentId = UUID.randomUUID().toString();
  Map<String,Object> response = new LinkedHashMap<>();
  response.put("paymentId",paymentId); response.put("status","ACCEPTED");
  response.put("amount",request.amount()); response.put("currency",request.currency());
  response.put("fromAccount",request.fromAccount()); response.put("toAccount",request.toAccount());
  try {
   String json=mapper.writeValueAsString(response);
   jdbc.update("insert into payments(payment_id,from_account,to_account,amount,currency,status) values (?,?,?,?,?,'ACCEPTED')",
     paymentId,request.fromAccount(),request.toAccount(),request.amount(),request.currency());
   jdbc.update("insert into idempotency_keys(idempotency_key,request_hash,response_body,http_status) values (?,?,?::jsonb,?)",
     key,hash,json,201);
   return new Result(201,response);
  } catch (JsonProcessingException e) { throw new IllegalStateException(e); }
 }

 private Result replayOrConflict(String key,String hash) {
  var rows=jdbc.query("select request_hash,response_body::text,http_status from idempotency_keys where idempotency_key=?",
    (rs,n)->new Stored(rs.getString(1),rs.getString(2),rs.getInt(3)),key);
  if(rows.isEmpty()) throw new IllegalStateException("Concurrent idempotency conflict; committed row not found");
  return replay(rows.get(0),hash);
 }
 private Result replay(Stored stored,String hash) {
  if(!stored.hash().equals(hash)) return new Result(409,Map.of("error","IDEMPOTENCY_KEY_REUSED",
    "message","Use a new key for a different request"));
  try {
   @SuppressWarnings("unchecked") Map<String,Object> body=mapper.readValue(stored.response(),Map.class);
   body.put("idempotentReplay",true);
   return new Result(stored.status(),body);
  } catch(JsonProcessingException e) { throw new IllegalStateException(e); }
 }
 private String hash(CreatePaymentRequest request) {
  try {
   byte[] bytes=mapper.writeValueAsString(request).getBytes(StandardCharsets.UTF_8);
   return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
  } catch(JsonProcessingException|NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
 }
 private record Stored(String hash,String response,int status) {}
 public record Result(int httpStatus,Map<String,Object> body) {}
}
