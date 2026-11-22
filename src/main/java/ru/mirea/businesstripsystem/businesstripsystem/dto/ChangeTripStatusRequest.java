package ru.mirea.businesstripsystem.businesstripsystem.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatus;

public record ChangeTripStatusRequest(
        @NotNull TripStatus status,
        @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal actualCost) {
}
