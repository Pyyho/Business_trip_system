package ru.mirea.businesstripsystem.businesstripsystem.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.mirea.businesstripsystem.businesstripsystem.exception.BusinessException;
import ru.mirea.businesstripsystem.businesstripsystem.exception.EntityNotFoundException;
import ru.mirea.businesstripsystem.businesstripsystem.model.BusinessTrip;
import ru.mirea.businesstripsystem.businesstripsystem.model.ExpenseCategory;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripExpense;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatus;
import ru.mirea.businesstripsystem.businesstripsystem.repository.BusinessTripRepository;
import ru.mirea.businesstripsystem.businesstripsystem.repository.TripExpenseRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TripExpenseService {
    private final TripExpenseRepository repository;
    private final BusinessTripRepository tripRepository;

    @Transactional
    public TripExpense create(
            long tripId,
            ExpenseCategory category,
            LocalDate date,
            String description,
            BigDecimal amount) {
        BusinessTrip trip = requireTrip(tripId);
        requireExpenseAllowed(trip);
        TripExpense value = new TripExpense(trip, category, date, normalize(description), amount);
        validate(value);
        return repository.save(value);
    }

    public List<TripExpense> findAll() {
        return repository.findAll();
    }

    public List<TripExpense> findByTripId(long tripId) {
        requireTrip(tripId);
        return repository.findByTripId(tripId);
    }

    public TripExpense findById(long id) {
        return repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Расход", id));
    }

    @Transactional
    public TripExpense update(
            long id,
            long tripId,
            ExpenseCategory category,
            LocalDate date,
            String description,
            BigDecimal amount) {
        TripExpense value = findById(id);
        requireExpenseAllowed(value.getTrip());
        BusinessTrip trip = requireTrip(tripId);
        requireExpenseAllowed(trip);
        value.setTrip(trip);
        value.setCategory(category);
        value.setExpenseDate(date);
        value.setDescription(normalize(description));
        value.setAmount(amount);
        validate(value);
        repository.save(value);
        return value;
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

    private static void requireExpenseAllowed(BusinessTrip trip) {
        if (trip.getStatus() == TripStatus.PLANNED || trip.getStatus() == TripStatus.CANCELLED) {
            throw new BusinessException(
                    "Расходы можно вносить только для согласованной, начатой или завершённой"
                            + " поездки.");
        }
    }

    private static void validate(TripExpense expense) {
        if (expense.getExpenseDate() == null
                || expense.getExpenseDate().isBefore(expense.getTrip().getStartDate())
                || expense.getExpenseDate().isAfter(expense.getTrip().getEndDate())) {
            throw new BusinessException("Дата расхода должна входить в период поездки.");
        }
        if (expense.getAmount() == null || expense.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Сумма расхода должна быть больше нуля.");
        }
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
