package ru.mirea.businesstripsystem.businesstripsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import ru.mirea.businesstripsystem.businesstripsystem.model.TransportType;

@Schema(example = """
        {
          "tripId": 1,
          "transportType": "TRAIN",
          "carrier": "РЖД",
          "ticketNumber": "AA123456",
          "departurePlace": "Москва",
          "arrivalPlace": "Казань",
          "departureAt": "2026-12-01T08:00:00",
          "arrivalAt": "2026-12-01T18:00:00",
          "cost": 3500
        }
        """)
public record TransportTicketRequest(
        @NotNull @Positive Long tripId,
        @NotNull TransportType transportType,
        @NotBlank @Size(min = 2, max = 150) String carrier,
        @NotBlank @Size(min = 1, max = 80) String ticketNumber,
        @NotBlank @Size(min = 2, max = 180) String departurePlace,
        @NotBlank @Size(min = 2, max = 180) String arrivalPlace,
        @NotNull LocalDateTime departureAt,
        @NotNull LocalDateTime arrivalAt,
        @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal cost) {
}
