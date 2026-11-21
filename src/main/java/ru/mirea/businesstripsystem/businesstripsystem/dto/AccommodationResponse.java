package ru.mirea.businesstripsystem.businesstripsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import ru.mirea.businesstripsystem.businesstripsystem.model.Accommodation;

public record AccommodationResponse(
        Long id,
        Long tripId,
        String hotelName,
        String address,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        BigDecimal cost) {
    public static AccommodationResponse from(Accommodation accommodation) {
        return new AccommodationResponse(
                accommodation.getId(),
                accommodation.getTrip().getId(),
                accommodation.getHotelName(),
                accommodation.getAddress(),
                accommodation.getCheckInDate(),
                accommodation.getCheckOutDate(),
                accommodation.getCost());
    }
}
