package ru.mirea.businesstripsystem.businesstripsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import ru.mirea.businesstripsystem.businesstripsystem.model.ExpenseCategory;

@Schema(example = """
        {
          "tripId": 1,
          "category": "MEALS",
          "expenseDate": "2026-12-02",
          "description": "Обед",
          "amount": 500
        }
        """)
public record TripExpenseRequest(
        @NotNull @Positive Long tripId,
        @NotNull ExpenseCategory category,
        @NotNull LocalDate expenseDate,
        @NotBlank @Size(min = 3, max = 300) String description,
        @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal amount) {

    public TripExpenseRequest {
        if (description != null) {
            description = description.trim();
        }
    }
}
