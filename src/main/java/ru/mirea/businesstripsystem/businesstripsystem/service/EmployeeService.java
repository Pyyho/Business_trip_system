package ru.mirea.businesstripsystem.businesstripsystem.service;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.mirea.businesstripsystem.businesstripsystem.exception.BusinessException;
import ru.mirea.businesstripsystem.businesstripsystem.exception.EntityNotFoundException;
import ru.mirea.businesstripsystem.businesstripsystem.model.Employee;
import ru.mirea.businesstripsystem.businesstripsystem.repository.BusinessTripRepository;
import ru.mirea.businesstripsystem.businesstripsystem.repository.EmployeeRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final EmployeeRepository employeeRepository;
    private final BusinessTripRepository tripRepository;

    @Transactional
    public Employee create(String fullName, String email, String department) {
        Employee employee =
                new Employee(
                        normalize(fullName),
                        normalize(email).toLowerCase(Locale.ROOT),
                        normalize(department));
        validate(employee);
        ensureUniqueEmail(employee.getEmail(), null);
        return employeeRepository.save(employee);
    }

    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    public List<String> findAllDepartments() {
        return employeeRepository.findAllDepartments();
    }

    public List<Employee> findByDepartment(String department) {
        return employeeRepository.findByDepartment(normalize(department));
    }

    public Employee findById(long id) {
        return employeeRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Сотрудник", id));
    }

    @Transactional
    public Employee update(long id, String fullName, String email, String department) {
        Employee employee = findById(id);
        employee.setFullName(normalize(fullName));
        employee.setEmail(normalize(email).toLowerCase(Locale.ROOT));
        employee.setDepartment(normalize(department));
        validate(employee);
        ensureUniqueEmail(employee.getEmail(), id);
        employeeRepository.save(employee);
        return employee;
    }

    @Transactional
    public void delete(long id) {
        findById(id);
        if (tripRepository.existsByEmployeeId(id)) {
            throw new BusinessException(
                    "Нельзя удалить сотрудника: с ним связаны служебные поездки.");
        }
        employeeRepository.deleteById(id);
    }

    private void validate(Employee employee) {
        if (employee.getFullName().length() < 3) {
            throw new BusinessException("ФИО должно содержать не менее 3 символов.");
        }
        if (!EMAIL.matcher(employee.getEmail()).matches()) {
            throw new BusinessException("Некорректный email сотрудника.");
        }
        if (employee.getDepartment().length() < 2) {
            throw new BusinessException("Название отдела должно содержать не менее 2 символов.");
        }
    }

    private void ensureUniqueEmail(String email, Long excludedId) {
        if (employeeRepository.existsByEmail(email, excludedId)) {
            throw new BusinessException("Сотрудник с таким email уже существует.");
        }
    }

    public List<Employee> findByHotelName(String hotelName) {
        return employeeRepository.findByHotelName(hotelName.trim());
    }
    public List<Employee> FindByKazan(String city) {
        return employeeRepository.findByKazan(city.trim());
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
