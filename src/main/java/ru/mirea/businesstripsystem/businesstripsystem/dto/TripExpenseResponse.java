package ru.mirea.businesstripsystem.businesstripsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import ru.mirea.businesstripsystem.businesstripsystem.model.ExpenseCategory;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripExpense;

public record TripExpenseResponse(
        Long id,
        Long tripId,
        ExpenseCategory category,
        LocalDate expenseDate,
        String description,
        BigDecimal amount) {
    public static TripExpenseResponse from(TripExpense expense) {
        return new TripExpenseResponse(
                expense.getId(),
                expense.getTrip().getId(),
                expense.getCategory(),
                expense.getExpenseDate(),
                expense.getDescription(),
                expense.getAmount());
    }
}
