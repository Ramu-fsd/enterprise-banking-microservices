package com.ram.fintech.distributedcache;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

@Repository
public class CustomerRepository {
    private final Map<String, CustomerProfile> data = new ConcurrentHashMap<>();
    private final AtomicLong versions = new AtomicLong(1);

    public CustomerRepository() {
        data.put("1001", new CustomerProfile("1001", "Ravi Kumar", "STANDARD", 1));
        data.put("1002", new CustomerProfile("1002", "Anita Sharma", "PREMIUM", 1));
    }

    public CustomerProfile findById(String id) {
        return data.get(id);
    }

    public CustomerProfile update(String id, UpdateCustomerRequest request) {
        CustomerProfile existing = data.get(id);
        if (existing == null) {
            throw new CustomerNotFoundException(id);
        }
        CustomerProfile updated = new CustomerProfile(
                id, request.name(), request.segment(), versions.incrementAndGet());
        data.put(id, updated);
        return updated;
    }
}
