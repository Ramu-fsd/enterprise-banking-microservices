package com.ram.fintech.platform.messaging;
public record AccountChangedEvent(String eventId,Long accountId,long version) {}
