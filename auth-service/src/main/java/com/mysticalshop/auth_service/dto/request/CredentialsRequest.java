package com.mysticalshop.auth_service.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CredentialsRequest(

        @NotBlank @Email @Size(max = 320)
        String email,

        @NotBlank @Size(min = 12, max = 72)
        String password
) {
}
