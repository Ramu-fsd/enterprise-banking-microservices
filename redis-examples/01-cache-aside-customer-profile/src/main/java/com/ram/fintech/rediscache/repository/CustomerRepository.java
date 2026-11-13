package com.ram.fintech.rediscache.repository;
import com.ram.fintech.rediscache.model.CustomerProfile;
import org.springframework.stereotype.Repository;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@Repository
public class CustomerRepository {
 private final Map<String,CustomerProfile> database = new ConcurrentHashMap<>();
 public CustomerRepository() {
  database.put("CUST-1001",new CustomerProfile("CUST-1001","Ananya Rao","PREMIUM","ACTIVE"));
  database.put("CUST-1002",new CustomerProfile("CUST-1002","Vikram Shah","STANDARD","ACTIVE"));
 }
 public CustomerProfile findById(String id) { return database.get(id); }
}
