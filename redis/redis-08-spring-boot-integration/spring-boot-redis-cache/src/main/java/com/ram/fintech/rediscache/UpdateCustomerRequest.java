package com.ram.fintech.rediscache;

import jakarta.validation.constraints.NotBlank;

public record UpdateCustomerRequest(
        @NotBlank String name,
        @NotBlank String segment
) {
}
