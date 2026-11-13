package com.ram.fintech.rediscache;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

@Repository
public class CustomerRepository {

    private final Map<String, Customer> customers = new ConcurrentHashMap<>();

    public CustomerRepository() {
        customers.put("1001", new Customer("1001", "Ravi Kumar", "STANDARD"));
        customers.put("1002", new Customer("1002", "Anita Sharma", "PREMIUM"));
    }

    public Customer findById(String id) {
        return customers.get(id);
    }

    public Customer save(Customer customer) {
        customers.put(customer.id(), customer);
        return customer;
    }
}
