package com.ram.fintech.cachettl.repository;
import com.ram.fintech.cachettl.model.CustomerProfile;
import org.springframework.stereotype.Repository;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@Repository
public class CustomerRepository {
 private final Map<String,CustomerProfile> data = new ConcurrentHashMap<>();
 public CustomerRepository() {
  data.put("CUST-2001", new CustomerProfile("CUST-2001","Meera Iyer","PREMIUM","ACTIVE",1));
  data.put("CUST-2002", new CustomerProfile("CUST-2002","Arjun Nair","STANDARD","ACTIVE",1));
 }
 public CustomerProfile find(String id) { return data.get(id); }
 public CustomerProfile updateSegment(String id,String segment) {
  return data.computeIfPresent(id,(key,old) -> new CustomerProfile(old.customerId(),old.fullName(),segment,old.status(),old.version()+1));
 }
}
