package ru.mirea.businesstripsystem.businesstripsystem.model;

import java.math.BigDecimal;
import java.time.LocalDate;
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
@Table(name = "business_trips")
public class BusinessTrip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @NotBlank
    @Size(min = 2, max = 180)
    @Column(nullable = false, length = 180)
    private String destination;

    @NotBlank
    @Size(min = 3, max = 500)
    @Column(nullable = false, length = 500)
    private String purpose;

    @NotNull
    @Column(nullable = false)
    private LocalDate startDate;

    @NotNull
    @Column(nullable = false)
    private LocalDate endDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TripStatus status;

    @NotNull
    @PositiveOrZero
    @Digits(integer = 12, fraction = 2)
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal plannedCost;

    @PositiveOrZero
    @Digits(integer = 12, fraction = 2)
    @Column(nullable = true, precision = 14, scale = 2)
    private BigDecimal actualCost;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime createdAt;

    public BusinessTrip(
            Employee employee,
            String destination,
            String purpose,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal plannedCost) {
        this.employee = employee;
        this.destination = destination;
        this.purpose = purpose;
        this.startDate = startDate;
        this.endDate = endDate;
        this.plannedCost = plannedCost;
        this.status = TripStatus.PLANNED;
        this.createdAt = LocalDateTime.now();
    }
}
