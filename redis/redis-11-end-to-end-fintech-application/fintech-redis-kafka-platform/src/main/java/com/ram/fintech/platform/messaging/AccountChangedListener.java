package com.ram.fintech.platform.messaging;
import com.ram.fintech.platform.account.AccountQueryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@Component
public class AccountChangedListener {
 private final AccountQueryService query;
 public AccountChangedListener(AccountQueryService query){this.query=query;}
 @KafkaListener(topics="account-events",groupId="account-cache-invalidator")
 public void onChanged(AccountChangedEvent event){query.evict(event.accountId());}
}
