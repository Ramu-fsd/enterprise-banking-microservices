package com.ram.fintech.platform.config;
import java.math.BigDecimal;
import com.ram.fintech.platform.account.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
@Configuration
public class DataInitializer {
 @Bean CommandLineRunner seed(AccountRepository repo){return args->{
  if(!repo.existsById(1001L))repo.save(new AccountEntity(1001L,new BigDecimal("10000.00")));
  if(!repo.existsById(1002L))repo.save(new AccountEntity(1002L,new BigDecimal("5000.00")));
 };}
}
