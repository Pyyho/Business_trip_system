package ru.mirea.businesstripsystem.businesstripsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record BusinessTripRequest(
        @NotNull @Positive Long employeeId,
        @NotBlank @Size(min = 2, max = 180) String destination,
        @NotBlank @Size(min = 3, max = 500) String purpose,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal plannedCost) {
}
