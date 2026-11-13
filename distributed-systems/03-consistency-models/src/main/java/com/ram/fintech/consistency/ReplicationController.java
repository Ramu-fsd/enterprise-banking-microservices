package com.ram.fintech.consistency;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/replication")
public class ReplicationController {

    private final ProfileStore store;

    public ReplicationController(ProfileStore store) {
        this.store = store;
    }

    @PostMapping("/sync")
    public SyncResponse synchronize() {
        return new SyncResponse(store.synchronize(), "SYNCHRONIZED");
    }

    public record SyncResponse(int replicatedProfiles, String status) {}
}
