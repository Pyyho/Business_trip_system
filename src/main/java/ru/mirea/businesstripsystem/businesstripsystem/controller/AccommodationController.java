package ru.mirea.businesstripsystem.businesstripsystem.controller;

import java.net.URI;
import java.util.Comparator;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ru.mirea.businesstripsystem.businesstripsystem.dto.AccommodationRequest;
import ru.mirea.businesstripsystem.businesstripsystem.dto.AccommodationResponse;
import ru.mirea.businesstripsystem.businesstripsystem.model.Accommodation;
import ru.mirea.businesstripsystem.businesstripsystem.service.AccommodationService;

@RestController
@RequestMapping("/accommodations")
@RequiredArgsConstructor
public class AccommodationController {
    private final AccommodationService service;

    @GetMapping
    public List<AccommodationResponse> list(
            @RequestParam(required = false) @PositiveOrZero Integer limit,
            @RequestParam(required = false) @Positive Long tripId) {
        var values = tripId == null ? service.findAll() : service.findByTripId(tripId);
        return values.stream()
                .sorted(Comparator.comparing(Accommodation::getId))
                .limit(limit == null ? Long.MAX_VALUE : limit)
                .map(AccommodationResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public AccommodationResponse get(@PathVariable @Positive Long id) {
        return AccommodationResponse.from(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<AccommodationResponse> create(
            @Valid @RequestBody AccommodationRequest request) {
        var entity =
                service.create(
                        request.tripId(),
                        request.hotelName(),
                        request.address(),
                        request.checkInDate(),
                        request.checkOutDate(),
                        request.cost());
        var response = AccommodationResponse.from(entity);
        return ResponseEntity.created(URI.create("/accommodations/" + response.id()))
                .body(response);
    }

    @PutMapping("/{id}")
    public AccommodationResponse update(
            @PathVariable @Positive Long id, @Valid @RequestBody AccommodationRequest request) {
        var entity =
                service.update(
                        id,
                        request.tripId(),
                        request.hotelName(),
                        request.address(),
                        request.checkInDate(),
                        request.checkOutDate(),
                        request.cost());
        return AccommodationResponse.from(entity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id) {
        service.delete(id);
    }
}
