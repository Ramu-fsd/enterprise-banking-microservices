package com.ram.fintech.distributedcache;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CustomerProfileChangedListener {
    private final CustomerProfileService profileService;

    public CustomerProfileChangedListener(CustomerProfileService profileService) {
        this.profileService = profileService;
    }

    @KafkaListener(topics = CustomerEventPublisher.TOPIC, groupId = "customer-cache-invalidator")
    public void onCustomerChanged(CustomerProfileChangedEvent event) {
        profileService.evict(event.customerId());
    }
}
