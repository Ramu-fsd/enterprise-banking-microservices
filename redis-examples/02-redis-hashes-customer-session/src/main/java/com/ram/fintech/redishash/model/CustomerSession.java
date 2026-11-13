package com.ram.fintech.redishash.model;
import java.util.Map;
public record CustomerSession(String sessionId, Map<String,String> attributes) {}
