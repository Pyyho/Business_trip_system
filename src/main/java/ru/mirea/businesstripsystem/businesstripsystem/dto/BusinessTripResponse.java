package ru.mirea.businesstripsystem.businesstripsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import ru.mirea.businesstripsystem.businesstripsystem.model.BusinessTrip;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatus;

public record BusinessTripResponse(
        Long id,
        Long employeeId,
        String destination,
        String purpose,
        LocalDate startDate,
        LocalDate endDate,
        TripStatus status,
        BigDecimal plannedCost,
        BigDecimal actualCost,
        LocalDateTime createdAt) {
    public static BusinessTripResponse from(BusinessTrip trip) {
        return new BusinessTripResponse(
                trip.getId(),
                trip.getEmployee().getId(),
                trip.getDestination(),
                trip.getPurpose(),
                trip.getStartDate(),
                trip.getEndDate(),
                trip.getStatus(),
                trip.getPlannedCost(),
                trip.getActualCost(),
                trip.getCreatedAt());
    }
}
