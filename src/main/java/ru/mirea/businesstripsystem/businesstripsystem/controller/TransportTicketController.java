package ru.mirea.businesstripsystem.businesstripsystem.controller;

import java.net.URI;
import java.util.Comparator;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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

import ru.mirea.businesstripsystem.businesstripsystem.config.OpenApiConfig;
import ru.mirea.businesstripsystem.businesstripsystem.dto.TransportTicketRequest;
import ru.mirea.businesstripsystem.businesstripsystem.dto.TransportTicketResponse;
import ru.mirea.businesstripsystem.businesstripsystem.model.TransportTicket;
import ru.mirea.businesstripsystem.businesstripsystem.service.TransportTicketService;

@RestController
@RequestMapping("/transport-tickets")
@RequiredArgsConstructor
@Tag(name = "Билеты", description = "Транспорт и маршруты командировок")
public class TransportTicketController {
    private final TransportTicketService service;

    @Operation(summary = "Получить список билетов")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "200", description = "Список записей", useReturnTypeSchema = true)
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

    @Operation(summary = "Найти билет по ID")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "200", description = "Запись найдена", useReturnTypeSchema = true)
    @GetMapping("/{id}")
    public TransportTicketResponse get(@PathVariable @Positive Long id) {
        return TransportTicketResponse.from(service.findById(id));
    }

    @Operation(summary = "Добавить билет")
    @ApiResponse(responseCode = "201", description = "Запись создана", useReturnTypeSchema = true,
            headers = @Header(name = "Location", description = "Адрес созданной записи",
                    schema = @Schema(type = "string")))
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.CONFLICT)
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

    @Operation(summary = "Изменить билет")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.CONFLICT)
    @ApiResponse(responseCode = "200", description = "Запись обновлена", useReturnTypeSchema = true)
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

    @Operation(summary = "Удалить билет")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "204", description = "Запись удалена")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id) {
        service.delete(id);
    }
}
