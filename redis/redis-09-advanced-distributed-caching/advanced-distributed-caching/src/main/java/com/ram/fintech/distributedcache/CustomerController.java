package com.ram.fintech.distributedcache;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerProfileService profileService;
    private final CustomerEventPublisher eventPublisher;

    public CustomerController(
            CustomerProfileService profileService,
            CustomerEventPublisher eventPublisher) {
        this.profileService = profileService;
        this.eventPublisher = eventPublisher;
    }

    @GetMapping("/{id}")
    public CustomerProfile get(@PathVariable String id) {
        return profileService.get(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerProfile> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateCustomerRequest request) {
        CustomerProfile updated = profileService.update(id, request);
        eventPublisher.publish(new CustomerProfileChangedEvent(id, updated.version()));
        return ResponseEntity.accepted().body(updated);
    }
}
