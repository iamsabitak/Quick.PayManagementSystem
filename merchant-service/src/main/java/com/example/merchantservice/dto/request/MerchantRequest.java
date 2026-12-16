package com.example.merchantservice.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;

public record MerchantRequest(
        @Null(message = "id must not be provided when creating a merchant") Long id,
        @NotBlank(message = "name is required") @Size(max = 255) String name,
        @NotBlank(message = "email is required") @Email(message = "email must be valid") @Size(max = 255) String email,
        @Size(max = 30) String phone,
        @Size(max = 500) String address
) {
}
