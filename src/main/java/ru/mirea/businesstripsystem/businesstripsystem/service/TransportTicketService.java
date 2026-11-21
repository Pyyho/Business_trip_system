package ru.mirea.businesstripsystem.businesstripsystem.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.mirea.businesstripsystem.businesstripsystem.exception.BusinessException;
import ru.mirea.businesstripsystem.businesstripsystem.exception.EntityNotFoundException;
import ru.mirea.businesstripsystem.businesstripsystem.model.BusinessTrip;
import ru.mirea.businesstripsystem.businesstripsystem.model.TransportTicket;
import ru.mirea.businesstripsystem.businesstripsystem.model.TransportType;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatus;
import ru.mirea.businesstripsystem.businesstripsystem.repository.BusinessTripRepository;
import ru.mirea.businesstripsystem.businesstripsystem.repository.TransportTicketRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransportTicketService {
    private final TransportTicketRepository repository;
    private final BusinessTripRepository tripRepository;

    @Transactional
    public TransportTicket create(
            long tripId,
            TransportType type,
            String carrier,
            String ticketNumber,
            String departurePlace,
            String arrivalPlace,
            LocalDateTime departureAt,
            LocalDateTime arrivalAt,
            BigDecimal cost) {
        BusinessTrip trip = requireTrip(tripId);
        requireEditableTrip(trip);
        TransportTicket ticket =
                new TransportTicket(
                        trip,
                        type,
                        normalize(carrier),
                        normalize(ticketNumber),
                        normalize(departurePlace),
                        normalize(arrivalPlace),
                        departureAt,
                        arrivalAt,
                        cost);
        validate(ticket);
        ensureUniqueNumber(ticket.getTicketNumber(), null);
        return repository.save(ticket);
    }

    public List<TransportTicket> findAll() {
        return repository.findAll();
    }

    public List<TransportTicket> findByTripId(long tripId) {
        requireTrip(tripId);
        return repository.findByTripId(tripId);
    }

    public TransportTicket findById(long id) {
        return repository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Транспортный билет", id));
    }

    @Transactional
    public TransportTicket update(
            long id,
            long tripId,
            TransportType type,
            String carrier,
            String ticketNumber,
            String departurePlace,
            String arrivalPlace,
            LocalDateTime departureAt,
            LocalDateTime arrivalAt,
            BigDecimal cost) {
        TransportTicket ticket = findById(id);
        requireEditableTrip(ticket.getTrip());
        BusinessTrip trip = requireTrip(tripId);
        requireEditableTrip(trip);
        ticket.setTrip(trip);
        ticket.setTransportType(type);
        ticket.setCarrier(normalize(carrier));
        ticket.setTicketNumber(normalize(ticketNumber));
        ticket.setDeparturePlace(normalize(departurePlace));
        ticket.setArrivalPlace(normalize(arrivalPlace));
        ticket.setDepartureAt(departureAt);
        ticket.setArrivalAt(arrivalAt);
        ticket.setCost(cost);
        validate(ticket);
        ensureUniqueNumber(ticket.getTicketNumber(), id);
        repository.save(ticket);
        return ticket;
    }

    @Transactional
    public void delete(long id) {
        findById(id);
        repository.deleteById(id);
    }

    private BusinessTrip requireTrip(long id) {
        return tripRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Служебная поездка", id));
    }

    private static void requireEditableTrip(BusinessTrip trip) {
        if (trip.getStatus() != TripStatus.PLANNED && trip.getStatus() != TripStatus.APPROVED) {
            throw new BusinessException("Билеты можно оформлять только до начала поездки.");
        }
    }

    private void ensureUniqueNumber(String number, Long excludedId) {
        if (repository.existsByTicketNumber(number, excludedId)) {
            throw new BusinessException("Билет с таким номером уже существует.");
        }
    }

    private static void validate(TransportTicket ticket) {
        if (ticket.getTransportType() == null) {
            throw new BusinessException("Вид транспорта обязателен.");
        }
        if (ticket.getCarrier().length() < 2 || ticket.getTicketNumber().isEmpty()) {
            throw new BusinessException("Перевозчик и номер билета обязательны.");
        }
        if (ticket.getDeparturePlace().length() < 2 || ticket.getArrivalPlace().length() < 2) {
            throw new BusinessException("Пункты отправления и прибытия обязательны.");
        }
        if (ticket.getDepartureAt() == null
                || ticket.getArrivalAt() == null
                || ticket.getArrivalAt().isBefore(ticket.getDepartureAt())) {
            throw new BusinessException("Прибытие не может быть раньше отправления.");
        }
        if (ticket.getDepartureAt().toLocalDate().isBefore(ticket.getTrip().getStartDate())
                || ticket.getArrivalAt().toLocalDate().isAfter(ticket.getTrip().getEndDate())) {
            throw new BusinessException("Даты билета должны входить в период поездки.");
        }
        if (ticket.getCost() == null || ticket.getCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Стоимость билета не может быть отрицательной.");
        }
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
