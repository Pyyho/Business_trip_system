package ru.mirea.businesstripsystem.businesstripsystem.controller;

import java.net.URI;
import java.util.Comparator;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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

import ru.mirea.businesstripsystem.businesstripsystem.dto.TransportTicketRequest;
import ru.mirea.businesstripsystem.businesstripsystem.dto.TransportTicketResponse;
import ru.mirea.businesstripsystem.businesstripsystem.model.TransportTicket;
import ru.mirea.businesstripsystem.businesstripsystem.service.TransportTicketService;

@RestController
@RequestMapping("/transport-tickets")
@RequiredArgsConstructor
public class TransportTicketController {
    private final TransportTicketService service;

    @GetMapping
    public List<TransportTicketResponse> list(
            @RequestParam(required = false) @PositiveOrZero Integer limit,
            @RequestParam(required = false) @Positive Long tripId) {
        var values = tripId == null ? service.findAll() : service.findByTripId(tripId);
        return values.stream()
                .sorted(Comparator.comparing(TransportTicket::getId))
                .limit(limit == null ? Long.MAX_VALUE : limit)
                .map(TransportTicketResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public TransportTicketResponse get(@PathVariable @Positive Long id) {
        return TransportTicketResponse.from(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<TransportTicketResponse> create(
            @Valid @RequestBody TransportTicketRequest request) {
        var entity =
                service.create(
                        request.tripId(),
                        request.transportType(),
                        request.carrier(),
                        request.ticketNumber(),
                        request.departurePlace(),
                        request.arrivalPlace(),
                        request.departureAt(),
                        request.arrivalAt(),
                        request.cost());
        var response = TransportTicketResponse.from(entity);
        return ResponseEntity.created(URI.create("/transport-tickets/" + response.id()))
                .body(response);
    }

    @PutMapping("/{id}")
    public TransportTicketResponse update(
            @PathVariable @Positive Long id, @Valid @RequestBody TransportTicketRequest request) {
        var entity =
                service.update(
                        id,
                        request.tripId(),
                        request.transportType(),
                        request.carrier(),
                        request.ticketNumber(),
                        request.departurePlace(),
                        request.arrivalPlace(),
                        request.departureAt(),
                        request.arrivalAt(),
                        request.cost());
        return TransportTicketResponse.from(entity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id) {
        service.delete(id);
    }
}
