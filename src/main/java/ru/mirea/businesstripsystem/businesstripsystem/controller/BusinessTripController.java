package ru.mirea.businesstripsystem.businesstripsystem.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ru.mirea.businesstripsystem.businesstripsystem.dto.BusinessTripRequest;
import ru.mirea.businesstripsystem.businesstripsystem.dto.BusinessTripResponse;
import ru.mirea.businesstripsystem.businesstripsystem.dto.ChangeTripStatusRequest;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatistics;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatus;
import ru.mirea.businesstripsystem.businesstripsystem.service.BusinessTripService;

@RestController
@RequestMapping("/business-trips")
@RequiredArgsConstructor
public class BusinessTripController {
    private final BusinessTripService service;

    @GetMapping
    public List<BusinessTripResponse> list(
            @RequestParam(required = false) @PositiveOrZero Integer limit,
            @RequestParam(required = false) TripStatus status,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) String employee,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(defaultValue = "id") String sort) {
        var trips = service.search(status, destination, employee, from, to, sort);
        return trips.stream()
                .limit(limit == null ? Long.MAX_VALUE : limit)
                .map(BusinessTripResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public BusinessTripResponse get(@PathVariable @Positive Long id) {
        return BusinessTripResponse.from(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<BusinessTripResponse> create(
            @Valid @RequestBody BusinessTripRequest request) {
        var entity =
                service.create(
                        request.employeeId(),
                        request.destination(),
                        request.purpose(),
                        request.startDate(),
                        request.endDate(),
                        request.plannedCost());
        var response = BusinessTripResponse.from(entity);
        return ResponseEntity.created(URI.create("/business-trips/" + response.id()))
                .body(response);
    }

    @PutMapping("/{id}")
    public BusinessTripResponse update(
            @PathVariable @Positive Long id, @Valid @RequestBody BusinessTripRequest request) {
        var entity =
                service.update(
                        id,
                        request.employeeId(),
                        request.destination(),
                        request.purpose(),
                        request.startDate(),
                        request.endDate(),
                        request.plannedCost());
        return BusinessTripResponse.from(entity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id) {
        service.delete(id);
    }

    @PatchMapping("/{id}/status")
    public BusinessTripResponse changeStatus(
            @PathVariable @Positive Long id, @Valid @RequestBody ChangeTripStatusRequest request) {
        var trip = service.changeStatus(id, request.status(), request.actualCost());
        return BusinessTripResponse.from(trip);
    }

    @GetMapping("/statistics")
    public TripStatistics statistics() {
        return service.statistics();
    }
}
