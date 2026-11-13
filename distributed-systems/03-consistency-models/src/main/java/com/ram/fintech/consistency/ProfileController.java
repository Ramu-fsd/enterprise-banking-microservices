package com.ram.fintech.consistency;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    private final ProfileStore store;

    public ProfileController(ProfileStore store) {
        this.store = store;
    }

    @GetMapping("/{customerId}/primary")
    public ProfileStore.ProfileSnapshot primary(@PathVariable String customerId) {
        return store.readPrimary(customerId);
    }

    @GetMapping("/{customerId}/replica")
    public ProfileStore.ProfileSnapshot replica(@PathVariable String customerId) {
        return store.readReplica(customerId);
    }

    @PutMapping("/{customerId}")
    public ProfileStore.ProfileSnapshot update(@PathVariable String customerId,
                                                @Valid @RequestBody UpdateProfileRequest request) {
        return store.update(customerId, request.email(), request.marketingOptIn());
    }

    @GetMapping("/{customerId}/session")
    public ProfileStore.ProfileSnapshot sessionRead(@PathVariable String customerId,
                                                    @RequestParam long minVersion) {
        try {
            return store.readAtLeastVersion(customerId, minVersion);
        } catch (ProfileStore.ReplicaBehindException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        }
    }

    public record UpdateProfileRequest(@NotBlank @Email String email, boolean marketingOptIn) {}
}
