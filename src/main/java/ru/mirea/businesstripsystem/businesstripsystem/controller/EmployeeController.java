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

import ru.mirea.businesstripsystem.businesstripsystem.dto.EmployeeRequest;
import ru.mirea.businesstripsystem.businesstripsystem.dto.EmployeeResponse;
import ru.mirea.businesstripsystem.businesstripsystem.model.Employee;
import ru.mirea.businesstripsystem.businesstripsystem.service.EmployeeService;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService service;

    @GetMapping
    public List<EmployeeResponse> list(
            @RequestParam(required = false) @PositiveOrZero Integer limit,
            @RequestParam(required = false) String department) {
        var values = department == null ? service.findAll() : service.findByDepartment(department);
        return values.stream()
                .sorted(Comparator.comparing(Employee::getId))
                .limit(limit == null ? Long.MAX_VALUE : limit)
                .map(EmployeeResponse::from)
                .toList();
    }

    // @GetMapping("/{id}")
   // public EmployeeResponse get(@PathVariable @Positive Long id) {
     //   return EmployeeResponse.from(service.findById(id));
  //  }

    @GetMapping("/departaments")
    public List<String> departments() {
        return service.findAllDepartments();
    }

    @PostMapping
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        var entity = service.create(request.fullName(), request.email(), request.department());
        var response = EmployeeResponse.from(entity);
        return ResponseEntity.created(URI.create("/employees/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(
            @PathVariable @Positive Long id, @Valid @RequestBody EmployeeRequest request) {
        var entity = service.update(id, request.fullName(), request.email(), request.department());
        return EmployeeResponse.from(entity);
    }

    @GetMapping("/by-hotel")
    public List<EmployeeResponse> findByHotelName(@RequestParam @NotBlank String hotelName) {
        return service.findByHotelName(hotelName).stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    @GetMapping("/kazan")
    public List<Employee> EmployeeInKazan() {
        return service.FindByKazan("Казань");
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id) {
        service.delete(id);
    }
}
