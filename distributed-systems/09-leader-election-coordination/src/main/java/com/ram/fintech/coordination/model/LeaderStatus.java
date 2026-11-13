package com.ram.fintech.coordination.model;
public record LeaderStatus(String cluster, String nodeId, boolean leader, String leaseKey, long leaseSeconds) {}
