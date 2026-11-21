package ru.mirea.businesstripsystem.businesstripsystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.mirea.businesstripsystem.businesstripsystem.model.Accommodation;

public interface AccommodationRepository extends JpaRepository<Accommodation, Long> {

    List<Accommodation> findByTripId(long tripId);
}
