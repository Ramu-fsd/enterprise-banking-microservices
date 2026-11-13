package com.ram.fintech.idempotency;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.math.BigDecimal;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class IdempotencyIntegrationTest {
 @Container static PostgreSQLContainer<?> postgres=new PostgreSQLContainer<>("postgres:16-alpine")
   .withDatabaseName("idempotency_db").withUsername("app").withPassword("app");
 @DynamicPropertySource static void db(DynamicPropertyRegistry r) {
  r.add("spring.datasource.url",postgres::getJdbcUrl);
  r.add("spring.datasource.username",postgres::getUsername);
  r.add("spring.datasource.password",postgres::getPassword);
 }
 @Autowired TestRestTemplate http;
 @Test void sameKeySamePayloadReplaysOriginal() {
  HttpHeaders h=new HttpHeaders(); h.setContentType(MediaType.APPLICATION_JSON); h.set("Idempotency-Key","request-001");
  var body=Map.of("fromAccount","A100","toAccount","A200","amount",new BigDecimal("125.50"),"currency","USD");
  var one=http.postForEntity("/api/payments",new HttpEntity<>(body,h),Map.class);
  var two=http.postForEntity("/api/payments",new HttpEntity<>(body,h),Map.class);
  assertThat(one.getStatusCode()).isEqualTo(HttpStatus.CREATED);
  assertThat(two.getStatusCode()).isEqualTo(HttpStatus.CREATED);
  assertThat(two.getBody().get("paymentId")).isEqualTo(one.getBody().get("paymentId"));
  assertThat(two.getBody().get("idempotentReplay")).isEqualTo(true);
 }
 @Test void sameKeyDifferentPayloadReturnsConflict() {
  HttpHeaders h=new HttpHeaders(); h.setContentType(MediaType.APPLICATION_JSON); h.set("Idempotency-Key","request-002");
  var a=Map.of("fromAccount","A100","toAccount","A200","amount",new BigDecimal("10.00"),"currency","USD");
  var b=Map.of("fromAccount","A100","toAccount","A300","amount",new BigDecimal("10.00"),"currency","USD");
  http.postForEntity("/api/payments",new HttpEntity<>(a,h),Map.class);
  var response=http.postForEntity("/api/payments",new HttpEntity<>(b,h),Map.class);
  assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
 }
 @Test void duplicateEventIsIgnored() {
  HttpHeaders h=new HttpHeaders(); h.setContentType(MediaType.APPLICATION_JSON);
  var event=Map.of("eventId","evt-001","paymentId","pay-001","eventType","PAYMENT_SETTLED");
  var one=http.postForEntity("/api/events/consume",new HttpEntity<>(event,h),Map.class);
  var two=http.postForEntity("/api/events/consume",new HttpEntity<>(event,h),Map.class);
  assertThat(one.getBody().get("processedNow")).isEqualTo(true);
  assertThat(two.getBody().get("processedNow")).isEqualTo(false);
 }
}
