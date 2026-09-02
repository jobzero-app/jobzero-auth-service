package com.jobzero.auth_service.dto;

import jakarta.validation.constraints.*;

public record SignupRequestDto(
        @NotBlank @Pattern(regexp = "^[a-zA-Z\\s]{2,50}$") String fullName,
        @NotBlank @Email(regexp = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$") String email,
        @NotBlank @Pattern(regexp = "^\\d{10}$") String mobile,
        @NotBlank @Pattern(regexp = "^([0-9]{9}[x|X|v|V]|[0-9]{12})$") String nic,
        @NotBlank String gender,
        @NotBlank @Size(min = 8, max = 64) String password
) {}