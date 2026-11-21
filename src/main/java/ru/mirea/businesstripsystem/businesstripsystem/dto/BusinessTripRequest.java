package ru.mirea.businesstripsystem.businesstripsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Schema(example = """
        {
          "employeeId": 1,
          "destination": "Казань",
          "purpose": "Конференция",
          "startDate": "2026-12-01",
          "endDate": "2026-12-05",
          "plannedCost": 20000
        }
        """)
public record BusinessTripRequest(
        @NotNull @Positive Long employeeId,
        @NotBlank @Size(min = 2, max = 180) String destination,
        @NotBlank @Size(min = 3, max = 500) String purpose,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal plannedCost) {
}
