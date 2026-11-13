package com.ram.fintech.distributedcache;

import jakarta.validation.constraints.NotBlank;

public record UpdateCustomerRequest(
        @NotBlank String name,
        @NotBlank String segment
) {
}
