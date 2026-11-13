package com.ram.fintech.distributedcache;

public record CustomerProfileChangedEvent(String customerId, long version) {
}
