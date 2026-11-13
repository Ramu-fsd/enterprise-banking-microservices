package com.ram.fintech.rediscache;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomerServiceTest {

    private CustomerRepository repository;
    private CustomerService service;

    @BeforeEach
    void setUp() {
        repository = mock(CustomerRepository.class);
        service = new CustomerService(repository);
    }

    @Test
    void returnsCustomerFromRepositoryOnMethodInvocation() {
        Customer customer = new Customer("1001", "Ravi Kumar", "STANDARD");
        when(repository.findById("1001")).thenReturn(customer);

        assertEquals(customer, service.getCustomer("1001"));
        verify(repository).findById("1001");
    }

    @Test
    void throwsWhenCustomerDoesNotExist() {
        when(repository.findById("404")).thenReturn(null);

        assertThrows(CustomerNotFoundException.class, () -> service.getCustomer("404"));
    }

    @Test
    void updatesExistingCustomer() {
        when(repository.findById("1001"))
                .thenReturn(new Customer("1001", "Old Name", "STANDARD"));
        Customer updated = new Customer("1001", "New Name", "PREMIUM");
        when(repository.save(updated)).thenReturn(updated);

        Customer result = service.updateCustomer(
                "1001", new UpdateCustomerRequest("New Name", "PREMIUM"));

        assertEquals(updated, result);
        verify(repository).save(updated);
    }

    @Test
    void rejectsUpdateForUnknownCustomer() {
        when(repository.findById("404")).thenReturn(null);

        assertThrows(CustomerNotFoundException.class,
                () -> service.updateCustomer("404",
                        new UpdateCustomerRequest("Unknown", "STANDARD")));
        verify(repository, never()).save(any());
    }
}
