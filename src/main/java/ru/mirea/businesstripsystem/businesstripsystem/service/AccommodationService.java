package ru.mirea.businesstripsystem.businesstripsystem.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.mirea.businesstripsystem.businesstripsystem.exception.BusinessException;
import ru.mirea.businesstripsystem.businesstripsystem.exception.EntityNotFoundException;
import ru.mirea.businesstripsystem.businesstripsystem.model.Accommodation;
import ru.mirea.businesstripsystem.businesstripsystem.model.BusinessTrip;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatus;
import ru.mirea.businesstripsystem.businesstripsystem.repository.AccommodationRepository;
import ru.mirea.businesstripsystem.businesstripsystem.repository.BusinessTripRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccommodationService {
    private final AccommodationRepository repository;
    private final BusinessTripRepository tripRepository;

    @Transactional
    public Accommodation create(
            long tripId,
            String hotelName,
            String address,
            LocalDate checkIn,
            LocalDate checkOut,
            BigDecimal cost) {
        BusinessTrip trip = requireTrip(tripId);
        requireEditableTrip(trip);
        Accommodation value =
                new Accommodation(
                        trip, normalize(hotelName), normalize(address), checkIn, checkOut, cost);
        validate(value);
        return repository.save(value);
    }

    public List<Accommodation> findAll() {
        return repository.findAll();
    }

    public List<Accommodation> findByTripId(long tripId) {
        requireTrip(tripId);
        return repository.findByTripId(tripId);
    }

    public Accommodation findById(long id) {
        return repository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Проживание", id));
    }

    @Transactional
    public Accommodation update(
            long id,
            long tripId,
            String hotelName,
            String address,
            LocalDate checkIn,
            LocalDate checkOut,
            BigDecimal cost) {
        Accommodation value = findById(id);
        requireEditableTrip(value.getTrip());
        BusinessTrip trip = requireTrip(tripId);
        requireEditableTrip(trip);
        value.setTrip(trip);
        value.setHotelName(normalize(hotelName));
        value.setAddress(normalize(address));
        value.setCheckInDate(checkIn);
        value.setCheckOutDate(checkOut);
        value.setCost(cost);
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

    private static void requireEditableTrip(BusinessTrip trip) {
        if (trip.getStatus() != TripStatus.PLANNED && trip.getStatus() != TripStatus.APPROVED) {
            throw new BusinessException("Проживание можно оформлять только до начала поездки.");
        }
    }

    private static void validate(Accommodation accommodation) {
        if (accommodation.getHotelName().length() < 2 || accommodation.getAddress().length() < 3) {
            throw new BusinessException("Название и адрес места проживания обязательны.");
        }
        if (accommodation.getCheckInDate() == null
                || accommodation.getCheckOutDate() == null
                || accommodation.getCheckOutDate().isBefore(accommodation.getCheckInDate())) {
            throw new BusinessException("Выезд из гостиницы не может быть раньше заселения.");
        }
        if (accommodation.getCheckInDate().isBefore(accommodation.getTrip().getStartDate())
                || accommodation.getCheckOutDate().isAfter(accommodation.getTrip().getEndDate())) {
            throw new BusinessException("Период проживания должен входить в период поездки.");
        }
        if (accommodation.getCost() == null || accommodation.getCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Стоимость проживания не может быть отрицательной.");
        }
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
