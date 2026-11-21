package ru.mirea.businesstripsystem.businesstripsystem.dto;

import ru.mirea.businesstripsystem.businesstripsystem.model.Employee;

public record EmployeeResponse(Long id, String fullName, String email, String department) {
    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFullName(),
                employee.getEmail(),
                employee.getDepartment());
    }
}
