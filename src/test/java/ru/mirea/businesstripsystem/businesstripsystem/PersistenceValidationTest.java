package ru.mirea.businesstripsystem.businesstripsystem;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolationException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ru.mirea.businesstripsystem.businesstripsystem.model.Employee;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PersistenceValidationTest {
    @Autowired EntityManager em;

    @Test
    void invalidEntityRejectedWithoutHttp() {
        assertThrows(
                ConstraintViolationException.class,
                () -> {
                    em.persist(new Employee(" ", "valid@example.org", "ИТ"));
                    em.flush();
                });
    }

    @Test
    void entitySurvivesPersistenceContextClear() {
        Employee e = new Employee("Иван Иванов", "valid@example.org", "ИТ");
        em.persist(e);
        em.flush();
        em.clear();
        assertEquals("Иван Иванов", em.find(Employee.class, e.getId()).getFullName());
    }
}
