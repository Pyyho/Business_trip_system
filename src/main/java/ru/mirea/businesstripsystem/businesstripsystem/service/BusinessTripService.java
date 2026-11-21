package ru.mirea.businesstripsystem.businesstripsystem.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.mirea.businesstripsystem.businesstripsystem.exception.BusinessException;
import ru.mirea.businesstripsystem.businesstripsystem.exception.EntityNotFoundException;
import ru.mirea.businesstripsystem.businesstripsystem.model.BusinessTrip;
import ru.mirea.businesstripsystem.businesstripsystem.model.Employee;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatistics;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatus;
import ru.mirea.businesstripsystem.businesstripsystem.repository.AccommodationRepository;
import ru.mirea.businesstripsystem.businesstripsystem.repository.BusinessTripRepository;
import ru.mirea.businesstripsystem.businesstripsystem.repository.EmployeeRepository;
import ru.mirea.businesstripsystem.businesstripsystem.repository.TransportTicketRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BusinessTripService {
    private final BusinessTripRepository tripRepository;
    private final EmployeeRepository employeeRepository;
    private final AccommodationRepository accommodations;
    private final TransportTicketRepository tickets;

    @Transactional
    public BusinessTrip create(
            long employeeId,
            String destination,
            String purpose,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal plannedCost) {
        Employee employee = requireEmployee(employeeId);
        BusinessTrip trip =
                new BusinessTrip(
                        employee,
                        normalize(destination),
                        normalize(purpose),
                        startDate,
                        endDate,
                        plannedCost);
        validate(trip);
        return tripRepository.save(trip);
    }

    public List<BusinessTrip> findAll() {
        return tripRepository.findAll();
    }

    public List<BusinessTrip> search(
            TripStatus status,
            String destination,
            String employee,
            LocalDate from,
            LocalDate to,
            String sort) {
        validateDateFilter(from, to);
        String destinationQuery = normalizeQuery(destination);
        String employeeQuery = normalizeQuery(employee);

        List<BusinessTrip> trips;
        if (employeeQuery != null) {
            trips = tripRepository.searchByEmployee(employeeQuery);
        } else if (destinationQuery != null) {
            trips = tripRepository.searchByDestination(destinationQuery);
        } else if (status != null) {
            trips = tripRepository.findByStatus(status);
        } else if (from != null) {
            trips = tripRepository.findByDateRange(from, to);
        } else {
            trips = tripRepository.findAll();
        }

        return trips.stream()
                .filter(trip -> status == null || trip.getStatus() == status)
                .filter(trip -> destinationQuery == null
                        || trip.getDestination().toLowerCase(Locale.ROOT).contains(destinationQuery))
                .filter(trip -> from == null
                        || (!trip.getStartDate().isAfter(to) && !trip.getEndDate().isBefore(from)))
                .sorted(sortOrder(sort).thenComparing(BusinessTrip::getId))
                .toList();
    }

    private static void validateDateFilter(LocalDate from, LocalDate to) {
        if ((from == null) != (to == null) || from != null && to.isBefore(from)) {
            throw new IllegalArgumentException(
                    "Укажите обе даты диапазона: начало не позже окончания.");
        }
    }

    private static String normalizeQuery(String query) {
        if (query == null) {
            return null;
        }
        if (query.isBlank()) {
            throw new IllegalArgumentException("Поисковая строка не может быть пустой.");
        }
        return query.trim().toLowerCase(Locale.ROOT);
    }

    private static Comparator<BusinessTrip> sortOrder(String sort) {
        return switch (sort) {
            case "id" -> Comparator.comparing(BusinessTrip::getId);
            case "startDate" -> Comparator.comparing(BusinessTrip::getStartDate);
            case "-startDate" -> Comparator.comparing(BusinessTrip::getStartDate).reversed();
            case "plannedCost" -> Comparator.comparing(BusinessTrip::getPlannedCost);
            case "-plannedCost" -> Comparator.comparing(BusinessTrip::getPlannedCost).reversed();
            default -> throw new IllegalArgumentException("Неизвестное поле сортировки: " + sort);
        };
    }

    public BusinessTrip findById(long id) {
        return tripRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Служебная поездка", id));
    }

    @Transactional
    public BusinessTrip update(
            long id,
            long employeeId,
            String destination,
            String purpose,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal plannedCost) {
        BusinessTrip trip = findById(id);
        if (trip.getStatus() != TripStatus.PLANNED) {
            throw new BusinessException("Изменять детали можно только у запланированной поездки.");
        }
        trip.setEmployee(requireEmployee(employeeId));
        trip.setDestination(normalize(destination));
        trip.setPurpose(normalize(purpose));
        trip.setStartDate(startDate);
        trip.setEndDate(endDate);
        trip.setPlannedCost(plannedCost);
        validate(trip);
        requireBookingsWithinDates(id, startDate, endDate);
        tripRepository.save(trip);
        return trip;
    }

    @Transactional
    public BusinessTrip changeStatus(long id, TripStatus target, BigDecimal actualCost) {
        BusinessTrip trip = findById(id);
        if (!trip.getStatus().canTransitionTo(target)) {
            throw new BusinessException(
                    "Запрещенный переход: " + trip.getStatus() + " -> " + target + ".");
        }
        if (target == TripStatus.COMPLETED) {
            if (actualCost == null || actualCost.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException(
                        "Для завершенной поездки нужна неотрицательная фактическая стоимость.");
            }
            trip.setActualCost(actualCost);
        } else if (actualCost != null) {
            throw new BusinessException("Фактическая стоимость указывается только при завершении.");
        }
        trip.setStatus(target);
        tripRepository.save(trip);
        return trip;
    }

    @Transactional
    public void delete(long id) {
        BusinessTrip trip = findById(id);
        if (trip.getStatus() == TripStatus.IN_PROGRESS
                || trip.getStatus() == TripStatus.COMPLETED) {
            throw new BusinessException("Нельзя удалить начатую или завершенную поездку.");
        }
        tripRepository.deleteById(id);
    }

    public TripStatistics statistics() {
        List<BusinessTrip> trips = tripRepository.findAll();
        long planned = count(trips, TripStatus.PLANNED);
        long active =
                trips.stream()
                        .filter(
                                t ->
                                        t.getStatus() == TripStatus.APPROVED
                                                || t.getStatus() == TripStatus.IN_PROGRESS)
                        .count();
        long completed = count(trips, TripStatus.COMPLETED);
        long cancelled = count(trips, TripStatus.CANCELLED);
        BigDecimal plannedCost =
                trips.stream()
                        .map(BusinessTrip::getPlannedCost)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal actualCost =
                trips.stream()
                        .map(BusinessTrip::getActualCost)
                        .filter(value -> value != null)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        double averageDays =
                trips.stream()
                        .mapToLong(
                                t -> ChronoUnit.DAYS.between(t.getStartDate(), t.getEndDate()) + 1)
                        .average()
                        .orElse(0.0);
        return new TripStatistics(
                trips.size(),
                planned,
                active,
                completed,
                cancelled,
                plannedCost,
                actualCost,
                averageDays);
    }

    private void requireBookingsWithinDates(long tripId, LocalDate startDate, LocalDate endDate) {
        for (var accommodation : accommodations.findByTripId(tripId)) {
            if (accommodation.getCheckInDate().isBefore(startDate)
                    || accommodation.getCheckOutDate().isAfter(endDate)) {
                throw new BusinessException("Новый период поездки исключает оформленное проживание.");
            }
        }
        for (var ticket : tickets.findByTripId(tripId)) {
            if (ticket.getDepartureAt().toLocalDate().isBefore(startDate)
                    || ticket.getArrivalAt().toLocalDate().isAfter(endDate)) {
                throw new BusinessException("Новый период поездки исключает оформленный билет.");
            }
        }
    }

    private Employee requireEmployee(long employeeId) {
        return employeeRepository
                .findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Сотрудник", employeeId));
    }

    private static long count(List<BusinessTrip> trips, TripStatus status) {
        return trips.stream().filter(t -> t.getStatus() == status).count();
    }

    private static void validate(BusinessTrip trip) {
        if (trip.getEmployee() == null || trip.getEmployee().getId() == null) {
            throw new BusinessException("Для поездки необходим существующий сотрудник.");
        }
        if (trip.getDestination().length() < 2) {
            throw new BusinessException("Место назначения должно содержать не менее 2 символов.");
        }
        if (trip.getPurpose().length() < 3) {
            throw new BusinessException("Цель поездки должна содержать не менее 3 символов.");
        }
        if (trip.getStartDate() == null
                || trip.getEndDate() == null
                || trip.getEndDate().isBefore(trip.getStartDate())) {
            throw new BusinessException("Дата окончания не может быть раньше даты начала.");
        }
        if (trip.getPlannedCost() == null || trip.getPlannedCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Плановая стоимость должна быть неотрицательной.");
        }
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
