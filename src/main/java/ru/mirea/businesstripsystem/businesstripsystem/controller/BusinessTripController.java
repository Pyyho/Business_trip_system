package ru.mirea.businesstripsystem.businesstripsystem.controller;

import java.net.URI;
import java.time.LocalDate;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ru.mirea.businesstripsystem.businesstripsystem.config.OpenApiConfig;
import ru.mirea.businesstripsystem.businesstripsystem.dto.BusinessTripRequest;
import ru.mirea.businesstripsystem.businesstripsystem.dto.BusinessTripResponse;
import ru.mirea.businesstripsystem.businesstripsystem.dto.ChangeTripStatusRequest;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatistics;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatus;
import ru.mirea.businesstripsystem.businesstripsystem.service.BusinessTripService;

@RestController
@RequestMapping("/business-trips")
@RequiredArgsConstructor
@Tag(name = "Командировки", description = "Сроки, стоимость, статусы и статистика")
public class BusinessTripController {
    private final BusinessTripService service;

    @Operation(summary = "Получить список командировок")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "200", description = "Список записей", useReturnTypeSchema = true)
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

    @Operation(summary = "Найти командировку по ID")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "200", description = "Запись найдена", useReturnTypeSchema = true)
    @GetMapping("/{id}")
    public BusinessTripResponse get(@PathVariable @Positive Long id) {
        return BusinessTripResponse.from(service.findById(id));
    }

    @Operation(summary = "Добавить командировку")
    @ApiResponse(responseCode = "201", description = "Запись создана", useReturnTypeSchema = true,
            headers = @Header(name = "Location", description = "Адрес созданной записи",
                    schema = @Schema(type = "string")))
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.CONFLICT)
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

    @Operation(summary = "Изменить командировку")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.CONFLICT)
    @ApiResponse(responseCode = "200", description = "Запись обновлена", useReturnTypeSchema = true)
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

    @Operation(summary = "Удалить командировку")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.CONFLICT)
    @ApiResponse(responseCode = "204", description = "Запись удалена")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id) {
        service.delete(id);
    }

    @Operation(summary = "Изменить статус командировки", description =
            "PLANNED → APPROVED → IN_PROGRESS → COMPLETED. Из PLANNED и APPROVED возможна отмена. "
                    + "При завершении укажите actualCost.")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.CONFLICT)
    @ApiResponse(responseCode = "200", description = "Статус обновлён", useReturnTypeSchema = true)
    @PatchMapping("/{id}/status")
    public BusinessTripResponse changeStatus(
            @PathVariable @Positive Long id, @Valid @RequestBody ChangeTripStatusRequest request) {
        var trip = service.changeStatus(id, request.status(), request.actualCost());
        return BusinessTripResponse.from(trip);
    }

    @Operation(summary = "Получить статистику командировок")
    @GetMapping("/statistics")
    public TripStatistics statistics() {
        return service.statistics();
    }
}
