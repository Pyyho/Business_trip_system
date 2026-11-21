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
import ru.mirea.businesstripsystem.businesstripsystem.dto.AccommodationRequest;
import ru.mirea.businesstripsystem.businesstripsystem.dto.AccommodationResponse;
import ru.mirea.businesstripsystem.businesstripsystem.model.Accommodation;
import ru.mirea.businesstripsystem.businesstripsystem.service.AccommodationService;

@RestController
@RequestMapping("/accommodations")
@RequiredArgsConstructor
@Tag(name = "Проживание", description = "Бронирование жилья на время командировки")
public class AccommodationController {
    private final AccommodationService service;

    @Operation(summary = "Получить список проживания")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "200", description = "Список записей", useReturnTypeSchema = true)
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

    @Operation(summary = "Найти проживание по ID")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "200", description = "Запись найдена", useReturnTypeSchema = true)
    @GetMapping("/{id}")
    public AccommodationResponse get(@PathVariable @Positive Long id) {
        return AccommodationResponse.from(service.findById(id));
    }

    @Operation(summary = "Добавить проживание")
    @ApiResponse(responseCode = "201", description = "Запись создана", useReturnTypeSchema = true,
            headers = @Header(name = "Location", description = "Адрес созданной записи",
                    schema = @Schema(type = "string")))
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.CONFLICT)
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

    @Operation(summary = "Изменить проживание")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiConfig.CONFLICT)
    @ApiResponse(responseCode = "200", description = "Запись обновлена", useReturnTypeSchema = true)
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

    @Operation(summary = "Удалить проживание")
    @ApiResponse(responseCode = "400", ref = OpenApiConfig.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiConfig.NOT_FOUND)
    @ApiResponse(responseCode = "204", description = "Запись удалена")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id) {
        service.delete(id);
    }
}
