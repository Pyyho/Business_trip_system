package ru.mirea.businesstripsystem.businesstripsystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.mirea.businesstripsystem.businesstripsystem.model.TripExpense;

public interface TripExpenseRepository extends JpaRepository<TripExpense, Long> {

    List<TripExpense> findByTripId(long tripId);
}
