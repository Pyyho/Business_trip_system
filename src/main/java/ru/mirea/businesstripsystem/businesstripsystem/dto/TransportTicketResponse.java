package ru.mirea.businesstripsystem.businesstripsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import ru.mirea.businesstripsystem.businesstripsystem.model.TransportTicket;
import ru.mirea.businesstripsystem.businesstripsystem.model.TransportType;

public record TransportTicketResponse(
        Long id,
        Long tripId,
        TransportType transportType,
        String carrier,
        String ticketNumber,
        String departurePlace,
        String arrivalPlace,
        LocalDateTime departureAt,
        LocalDateTime arrivalAt,
        BigDecimal cost) {
    public static TransportTicketResponse from(TransportTicket ticket) {
        return new TransportTicketResponse(
                ticket.getId(),
                ticket.getTrip().getId(),
                ticket.getTransportType(),
                ticket.getCarrier(),
                ticket.getTicketNumber(),
                ticket.getDeparturePlace(),
                ticket.getArrivalPlace(),
                ticket.getDepartureAt(),
                ticket.getArrivalAt(),
                ticket.getCost());
    }
}
