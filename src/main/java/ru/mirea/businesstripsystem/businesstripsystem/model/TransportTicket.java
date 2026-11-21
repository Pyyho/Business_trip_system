package ru.mirea.businesstripsystem.businesstripsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "transport_tickets")
public class TransportTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private BusinessTrip trip;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransportType transportType;

    @NotBlank
    @Size(min = 2, max = 150)
    @Column(nullable = false, length = 150)
    private String carrier;

    @NotBlank
    @Size(min = 1, max = 80)
    @Column(nullable = false, length = 80)
    private String ticketNumber;

    @NotBlank
    @Size(min = 2, max = 180)
    @Column(nullable = false, length = 180)
    private String departurePlace;

    @NotBlank
    @Size(min = 2, max = 180)
    @Column(nullable = false, length = 180)
    private String arrivalPlace;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime departureAt;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime arrivalAt;

    @NotNull
    @PositiveOrZero
    @Digits(integer = 12, fraction = 2)
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal cost;

    public TransportTicket(
            BusinessTrip trip,
            TransportType transportType,
            String carrier,
            String ticketNumber,
            String departurePlace,
            String arrivalPlace,
            LocalDateTime departureAt,
            LocalDateTime arrivalAt,
            BigDecimal cost) {
        this.trip = trip;
        this.transportType = transportType;
        this.carrier = carrier;
        this.ticketNumber = ticketNumber;
        this.departurePlace = departurePlace;
        this.arrivalPlace = arrivalPlace;
        this.departureAt = departureAt;
        this.arrivalAt = arrivalAt;
        this.cost = cost;
    }
}
