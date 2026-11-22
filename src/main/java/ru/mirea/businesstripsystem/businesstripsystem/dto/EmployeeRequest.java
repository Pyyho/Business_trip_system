package ru.mirea.businesstripsystem.businesstripsystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmployeeRequest(
        @NotBlank @Size(min = 3, max = 150) String fullName,
        @NotBlank @Size(min = 1, max = 180) @Email String email,
        @NotBlank @Size(min = 2, max = 120) String department) {
}
