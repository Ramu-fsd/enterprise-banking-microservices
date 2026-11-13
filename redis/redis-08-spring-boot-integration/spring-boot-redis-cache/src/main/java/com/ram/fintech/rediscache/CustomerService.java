package com.ram.fintech.rediscache;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private static final String CACHE_NAME = "customer-profile";

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    @Cacheable(cacheNames = CACHE_NAME, key = "#id")
    public Customer getCustomer(String id) {
        Customer customer = repository.findById(id);
        if (customer == null) {
            throw new CustomerNotFoundException(id);
        }
        return customer;
    }

    @CachePut(cacheNames = CACHE_NAME, key = "#result.id()")
    public Customer updateCustomer(String id, UpdateCustomerRequest request) {
        if (repository.findById(id) == null) {
            throw new CustomerNotFoundException(id);
        }
        return repository.save(new Customer(id, request.name(), request.segment()));
    }

    @CacheEvict(cacheNames = CACHE_NAME, key = "#id")
    public void evictCustomer(String id) {
        // Cache eviction is performed by Spring after this method completes.
    }
}
