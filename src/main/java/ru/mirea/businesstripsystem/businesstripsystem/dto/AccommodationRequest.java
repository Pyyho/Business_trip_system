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
          "tripId": 1,
          "hotelName": "Отель Центр",
          "address": "Центральная 1",
          "checkInDate": "2026-12-01",
          "checkOutDate": "2026-12-05",
          "cost": 12000
        }
        """)
public record AccommodationRequest(
        @NotNull @Positive Long tripId,
        @NotBlank @Size(min = 2, max = 180) String hotelName,
        @NotBlank @Size(min = 3, max = 300) String address,
        @NotNull LocalDate checkInDate,
        @NotNull LocalDate checkOutDate,
        @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal cost) {
}
