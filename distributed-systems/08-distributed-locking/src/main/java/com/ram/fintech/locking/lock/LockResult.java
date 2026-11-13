package com.ram.fintech.locking.lock;
public record LockResult(boolean acquired, String lockKey, String ownerToken, long leaseMillis) {}
