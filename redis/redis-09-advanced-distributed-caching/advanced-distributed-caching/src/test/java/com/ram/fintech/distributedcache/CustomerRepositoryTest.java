package com.ram.fintech.distributedcache;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CustomerRepositoryTest {
    @Test
    void updatesCustomerAndIncrementsVersion() {
        CustomerRepository repository = new CustomerRepository();
        CustomerProfile before = repository.findById("1001");

        CustomerProfile after = repository.update(
                "1001", new UpdateCustomerRequest("Ravi Updated", "PREMIUM"));

        assertEquals("Ravi Updated", after.name());
        assertEquals("PREMIUM", after.segment());
        assertTrue(after.version() > before.version());
    }

    @Test
    void throwsForUnknownCustomer() {
        CustomerRepository repository = new CustomerRepository();
        assertThrows(CustomerNotFoundException.class,
                () -> repository.update("missing",
                        new UpdateCustomerRequest("Nobody", "STANDARD")));
    }
}
