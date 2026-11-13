package com.ram.fintech.redisops;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/redis-ops")
public class RedisOpsController {
    private final RedisOperationService service;

    public RedisOpsController(RedisOperationService service) {
        this.service = service;
    }

    @GetMapping("/cache")
    public RedisOperationService.CacheResult cache(@RequestParam(defaultValue = "customer:CUST-1001") String key) {
        return service.getOrLoad(key);
    }

    @GetMapping("/health")
    public RedisOperationService.RedisHealthResult health() {
        return service.ping();
    }
}
