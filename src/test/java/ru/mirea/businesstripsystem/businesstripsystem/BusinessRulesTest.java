package ru.mirea.businesstripsystem.businesstripsystem;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ru.mirea.businesstripsystem.businesstripsystem.exception.BusinessException;
import ru.mirea.businesstripsystem.businesstripsystem.model.BusinessTrip;
import ru.mirea.businesstripsystem.businesstripsystem.model.ExpenseCategory;
import ru.mirea.businesstripsystem.businesstripsystem.model.TransportType;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatus;
import ru.mirea.businesstripsystem.businesstripsystem.service.AccommodationService;
import ru.mirea.businesstripsystem.businesstripsystem.service.BusinessTripService;
import ru.mirea.businesstripsystem.businesstripsystem.service.EmployeeService;
import ru.mirea.businesstripsystem.businesstripsystem.service.TransportTicketService;
import ru.mirea.businesstripsystem.businesstripsystem.service.TripExpenseService;

import java.math.BigDecimal;
import java.time.LocalDate;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BusinessRulesTest {
    private static final LocalDate START = LocalDate.of(2026, 12, 1);
    private static final LocalDate END = LocalDate.of(2026, 12, 5);

    @Autowired private MockMvc mvc;
    @Autowired private EmployeeService employees;
    @Autowired private BusinessTripService trips;
    @Autowired private AccommodationService accommodations;
    @Autowired private TransportTicketService tickets;
    @Autowired private TripExpenseService expenses;

    private BusinessTrip createTrip(String email) {
        var employee = employees.create("Тестовый сотрудник", email, "ИТ");
        return trips.create(employee.getId(), "Казань", "Встреча", START, END, BigDecimal.TEN);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "employees",
                "business-trips",
                "transport-tickets",
                "accommodations",
                "trip-expenses"
            })
    void validatesIdAndLimitForEveryResource(String resource) throws Exception {
        mvc.perform(get("/" + resource + "/0")).andExpect(status().isBadRequest());
        mvc.perform(get("/" + resource + "?limit=-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/" + resource + "?limit=0"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"transport-tickets", "accommodations", "trip-expenses"})
    void validatesTripFilter(String resource) throws Exception {
        mvc.perform(get("/" + resource + "?tripId=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/" + resource + "?tripId=999999999")).andExpect(status().isNotFound());
    }

    @Test
    void validationErrorsNameTheFields() throws Exception {
        mvc.perform(
                        post("/business-trips")
                                .contentType("application/json")
                                .content(
                                        """
                                        {
                                          "employeeId": 0,
                                          "destination": " ",
                                          "purpose": "Встреча",
                                          "startDate": "2026-12-01",
                                          "endDate": "2026-12-05",
                                          "plannedCost": -1
                                        }
                                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("employeeId")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("destination")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("plannedCost")));
        mvc.perform(patch("/business-trips/1/status").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("status")));
    }

    @Test
    void cannotMoveBookingsAwayFromStartedTrip() {
        var source = createTrip("source@example.org");
        var target = createTrip("target@example.org");
        var accommodation =
                accommodations.create(
                        source.getId(), "Отель", "Улица 1", START, END, BigDecimal.TEN);
        var ticket =
                tickets.create(
                        source.getId(),
                        TransportType.TRAIN,
                        "РЖД",
                        "MOVE-1",
                        "Москва",
                        "Казань",
                        START.atTime(8, 0),
                        START.atTime(18, 0),
                        BigDecimal.TEN);
        trips.changeStatus(source.getId(), TripStatus.APPROVED, null);
        trips.changeStatus(source.getId(), TripStatus.IN_PROGRESS, null);

        assertThrows(
                BusinessException.class,
                () ->
                        accommodations.update(
                                accommodation.getId(),
                                target.getId(),
                                "Отель",
                                "Улица 1",
                                START,
                                END,
                                BigDecimal.TEN));
        assertThrows(
                BusinessException.class,
                () ->
                        tickets.update(
                                ticket.getId(),
                                target.getId(),
                                TransportType.TRAIN,
                                "РЖД",
                                "MOVE-1",
                                "Москва",
                                "Казань",
                                START.atTime(8, 0),
                                START.atTime(18, 0),
                                BigDecimal.TEN));
        assertEquals(
                source.getId(), accommodations.findById(accommodation.getId()).getTrip().getId());
        assertEquals(source.getId(), tickets.findById(ticket.getId()).getTrip().getId());
    }

    @Test
    void cannotMoveExpenseAwayFromCancelledTrip() {
        var source = createTrip("source@example.org");
        var target = createTrip("target@example.org");
        trips.changeStatus(source.getId(), TripStatus.APPROVED, null);
        trips.changeStatus(target.getId(), TripStatus.APPROVED, null);
        var expense =
                expenses.create(
                        source.getId(), ExpenseCategory.MEALS, START, "Обед", BigDecimal.TEN);
        trips.changeStatus(source.getId(), TripStatus.CANCELLED, null);

        assertThrows(
                BusinessException.class,
                () ->
                        expenses.update(
                                expense.getId(),
                                target.getId(),
                                ExpenseCategory.MEALS,
                                START,
                                "Обед",
                                BigDecimal.TEN));
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void invalidDateChangeRollsBackInDatabase() {
        var trip = createTrip("rollback@example.org");
        long employeeId = trip.getEmployee().getId();
        var accommodation =
                accommodations.create(trip.getId(), "Отель", "Улица 1", START, END, BigDecimal.TEN);
        try {
            assertThrows(
                    BusinessException.class,
                    () ->
                            trips.update(
                                    trip.getId(),
                                    employeeId,
                                    "Самара",
                                    "Встреча",
                                    START.plusDays(1),
                                    END,
                                    BigDecimal.TEN));
            var saved = trips.findById(trip.getId());
            assertEquals(START, saved.getStartDate());
            assertEquals("Казань", saved.getDestination());
        } finally {
            accommodations.delete(accommodation.getId());
            trips.delete(trip.getId());
            employees.delete(employeeId);
        }
    }

    @Test
    void rejectsReversedDatesAndDatesOutsideTrip() {
        var trip = createTrip("dates@example.org");
        assertThrows(
                BusinessException.class,
                () ->
                        accommodations.create(
                                trip.getId(), "Отель", "Улица 1", END, START, BigDecimal.TEN));
        assertThrows(
                BusinessException.class,
                () ->
                        tickets.create(
                                trip.getId(),
                                TransportType.TRAIN,
                                "РЖД",
                                "DATE-1",
                                "Москва",
                                "Казань",
                                START.atTime(18, 0),
                                START.atTime(8, 0),
                                BigDecimal.TEN));
        trips.changeStatus(trip.getId(), TripStatus.APPROVED, null);
        assertThrows(
                BusinessException.class,
                () ->
                        expenses.create(
                                trip.getId(),
                                ExpenseCategory.MEALS,
                                END.plusDays(1),
                                "Обед",
                                BigDecimal.TEN));
        assertThrows(
                BusinessException.class,
                () ->
                        expenses.create(
                                trip.getId(),
                                ExpenseCategory.MEALS,
                                START,
                                "Обед",
                                BigDecimal.ZERO));
    }

    @Test
    void departmentFilterIgnoresCaseAndSurroundingSpaces() throws Exception {
        employees.create("Первый сотрудник", "first@example.org", "Support");
        employees.create("Второй сотрудник", "second@example.org", "Sales");
        mvc.perform(get("/employees").param("department", " support "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("first@example.org"));
    }
}
