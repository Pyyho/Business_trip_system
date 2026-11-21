package ru.mirea.businesstripsystem.businesstripsystem.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatus;

@Schema(example = """
        {
          "status": "APPROVED"
        }
        """)
public record ChangeTripStatusRequest(
        @NotNull TripStatus status,
        @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal actualCost) {
}
