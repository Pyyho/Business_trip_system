package ru.mirea.businesstripsystem.businesstripsystem;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import ru.mirea.businesstripsystem.businesstripsystem.model.*;
import ru.mirea.businesstripsystem.businesstripsystem.service.*;

import java.math.BigDecimal;
import java.time.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RestApiTest {
    @Autowired MockMvc mvc;
    @Autowired EmployeeService employees;
    @Autowired BusinessTripService trips;
    @Autowired AccommodationService accommodations;
    @Autowired TransportTicketService tickets;
    @Autowired TripExpenseService expenses;

    private BusinessTrip trip() {
        var e = employees.create("Иван Иванов", "ivan@example.org", "ИТ");
        return trips.create(
                e.getId(),
                "Казань",
                "Конференция",
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5),
                new BigDecimal("10000.00"));
    }

    @Test
    void employeeCrudAndDto() throws Exception {
        mvc.perform(
                        post("/employees")
                                .contentType("application/json")
                                .content(
                                        """
                                        {
                                          "fullName": "Иван Иванов",
                                          "email": "ivan@example.org",
                                          "department": "ИТ",
                                          "id": 999
                                        }
                                        """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber());
        long id = employees.findAll().getFirst().getId();
        mvc.perform(
                        put("/employees/" + id)
                                .contentType("application/json")
                                .content(
                                        """
                                        {
                                          "fullName": "Петр Петров",
                                          "email": "petr@example.org",
                                          "department": "ИТ"
                                        }
                                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Петр Петров"));
        mvc.perform(delete("/employees/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/employees/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void findEmployeesByHotelName() throws Exception {
        var trip = trip();
        accommodations.create(trip.getId(), "Отель Центр", "Улица 1",
                trip.getStartDate(), trip.getEndDate(), BigDecimal.TEN);
        accommodations.create(trip.getId(), "Отель Центр", "Улица 2",
                trip.getStartDate(), trip.getEndDate(), BigDecimal.TEN);
        employees.create("Пётр Петров", "petr@example.org", "ИТ");

        mvc.perform(get("/employees/by-hotel").param("hotelName", "  ОТЕЛЬ ЦЕНТР  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("ivan@example.org"));
        mvc.perform(get("/employees/by-hotel").param("hotelName", "Другой отель"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
        mvc.perform(get("/employees/by-hotel").param("hotelName", " "))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/employees/by-hotel"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void dtoErrorsContainFields() throws Exception {
        mvc.perform(
                        post("/employees")
                                .contentType("application/json")
                                .content(
                                        """
                                        {
                                          "fullName": " ",
                                          "email": "bad",
                                          "department": ""
                                        }
                                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void invalidParametersAndJson() throws Exception {
        for (String url :
                new String[] {
                    "/employees/abc",
                    "/employees/0",
                    "/employees?limit=-1",
                    "/business-trips?status=UNKNOWN"
                }) mvc.perform(get(url)).andExpect(status().isBadRequest());
        mvc.perform(post("/employees").contentType("application/json").content("{"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/employees?limit=0"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void missingParentAndDuplicateEmail() throws Exception {
        mvc.perform(
                        post("/business-trips")
                                .contentType("application/json")
                                .content(
                                        """
                                        {
                                          "employeeId": 9999,
                                          "destination": "Казань",
                                          "purpose": "Встреча",
                                          "startDate": "2026-12-01",
                                          "endDate": "2026-12-05",
                                          "plannedCost": 100
                                        }
                                        """))
                .andExpect(status().isNotFound());
        trip();
        mvc.perform(
                        post("/employees")
                                .contentType("application/json")
                                .content(
                                        """
                                        {
                                          "fullName": "Иван Иванов",
                                          "email": "IVAN@example.org",
                                          "department": "ИТ"
                                        }
                                        """))
                .andExpect(status().isConflict());
    }

    @Test
    void lifecycleCompletionAndTerminalConflict() throws Exception {
        long id = trip().getId();
        mvc.perform(
                        patch("/business-trips/" + id + "/status")
                                .contentType("application/json")
                                .content("{}"))
                .andExpect(status().isBadRequest());
        for (String state : new String[] {"APPROVED", "IN_PROGRESS"})
            mvc.perform(
                            patch("/business-trips/" + id + "/status")
                                    .contentType("application/json")
                                    .content("{\"status\":\"" + state + "\"}"))
                    .andExpect(status().isOk());
        mvc.perform(
                        patch("/business-trips/" + id + "/status")
                                .contentType("application/json")
                                .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isConflict());
        mvc.perform(
                        patch("/business-trips/" + id + "/status")
                                .contentType("application/json")
                                .content("{\"status\":\"COMPLETED\",\"actualCost\":123.45}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.actualCost").value(123.45));
        mvc.perform(
                        patch("/business-trips/" + id + "/status")
                                .contentType("application/json")
                                .content("{\"status\":\"PLANNED\"}"))
                .andExpect(status().isConflict());
        mvc.perform(delete("/business-trips/" + id)).andExpect(status().isConflict());
    }

    @Test
    void allChildApisAndRules() throws Exception {
        var t = trip();
        long id = t.getId();
        String accommodation =
                """
                {
                  "tripId": %d,
                  "hotelName": "Отель",
                  "address": "Центральная 1",
                  "checkInDate": "2026-12-01",
                  "checkOutDate": "2026-12-05",
                  "cost": 100
                }
                """
                        .formatted(id);
        String ticket =
                """
                {
                  "tripId": %d,
                  "transportType": "TRAIN",
                  "carrier": "РЖД",
                  "ticketNumber": "AB-1",
                  "departurePlace": "Москва",
                  "arrivalPlace": "Казань",
                  "departureAt": "2026-12-01T10:00:00",
                  "arrivalAt": "2026-12-01T18:00:00",
                  "cost": 100
                }
                """
                        .formatted(id);
        String expense =
                """
                {
                  "tripId": %d,
                  "category": "MEALS",
                  "expenseDate": "2026-12-02",
                  "description": "Обед",
                  "amount": 10
                }
                """
                        .formatted(id);
        mvc.perform(post("/accommodations").contentType("application/json").content(accommodation))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tripId").value(id));
        mvc.perform(post("/transport-tickets").contentType("application/json").content(ticket))
                .andExpect(status().isCreated());
        mvc.perform(post("/transport-tickets").contentType("application/json").content(ticket))
                .andExpect(status().isConflict());
        mvc.perform(post("/trip-expenses").contentType("application/json").content(expense))
                .andExpect(status().isConflict());
        trips.changeStatus(id, TripStatus.APPROVED, null);
        mvc.perform(post("/trip-expenses").contentType("application/json").content(expense))
                .andExpect(status().isCreated());
        mvc.perform(
                        post("/accommodations")
                                .contentType("application/json")
                                .content(accommodation.replace("2026-12-05", "2026-12-06")))
                .andExpect(status().isConflict());
        for (String path : new String[] {"accommodations", "transport-tickets", "trip-expenses"})
            mvc.perform(get("/" + path + "?tripId=" + id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(delete("/employees/" + t.getEmployee().getId()))
                .andExpect(status().isConflict());
        trips.changeStatus(id, TripStatus.IN_PROGRESS, null);
        mvc.perform(post("/accommodations").contentType("application/json").content(accommodation))
                .andExpect(status().isConflict());
    }

    @Test
    void healthEndpointReportsUp() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void childUpdateAndDelete() throws Exception {
        var t = trip();
        long id = t.getId();
        var a =
                accommodations.create(
                        id, "Отель", "Улица 1", t.getStartDate(), t.getEndDate(), BigDecimal.TEN);
        mvc.perform(
                        put("/accommodations/" + a.getId())
                                .contentType("application/json")
                                .content(
                                        """
                                        {
                                          "tripId": %d,
                                          "hotelName": "Новый отель",
                                          "address": "Улица 2",
                                          "checkInDate": "2026-12-01",
                                          "checkOutDate": "2026-12-05",
                                          "cost": 20
                                        }
                                        """
                                                .formatted(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cost").value(20));
        var ticket =
                tickets.create(
                        id,
                        TransportType.TRAIN,
                        "РЖД",
                        "T-2",
                        "Москва",
                        "Казань",
                        t.getStartDate().atTime(8, 0),
                        t.getStartDate().atTime(18, 0),
                        BigDecimal.TEN);
        mvc.perform(
                        put("/transport-tickets/" + ticket.getId())
                                .contentType("application/json")
                                .content(
                                        """
                                        {
                                          "tripId": %d,
                                          "transportType": "BUS",
                                          "carrier": "Автобус",
                                          "ticketNumber": "T-2",
                                          "departurePlace": "Москва",
                                          "arrivalPlace": "Казань",
                                          "departureAt": "2026-12-01T08:00:00",
                                          "arrivalAt": "2026-12-01T18:00:00",
                                          "cost": 30
                                        }
                                        """
                                                .formatted(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transportType").value("BUS"));
        trips.changeStatus(id, TripStatus.APPROVED, null);
        var e =
                expenses.create(
                        id, ExpenseCategory.MEALS, t.getStartDate(), "Обед", BigDecimal.TEN);
        mvc.perform(
                        put("/trip-expenses/" + e.getId())
                                .contentType("application/json")
                                .content(
                                        """
                                        {
                                          "tripId": %d,
                                          "category": "OTHER",
                                          "expenseDate": "2026-12-01",
                                          "description": "Такси",
                                          "amount": 40
                                        }
                                        """
                                                .formatted(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(40));
        String[] paths = {
            "/accommodations/" + a.getId(),
            "/transport-tickets/" + ticket.getId(),
            "/trip-expenses/" + e.getId()
        };
        for (String path : paths) {
            mvc.perform(delete(path)).andExpect(status().isNoContent());
            mvc.perform(get(path)).andExpect(status().isNotFound());
        }
    }

    @Test
    void tripUpdateFiltersAndDelete() throws Exception {
        var t = trip();
        mvc.perform(
                        put("/business-trips/" + t.getId())
                                .contentType("application/json")
                                .content(
                                        """
                                        {
                                          "employeeId": %d,
                                          "destination": "Самара",
                                          "purpose": "Переговоры",
                                          "startDate": "2026-12-01",
                                          "endDate": "2026-12-05",
                                          "plannedCost": 500
                                        }
                                        """
                                                .formatted(t.getEmployee().getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destination").value("Самара"));
        mvc.perform(
                        get(
                                "/business-trips?destination=сам&employee=иван&status=PLANNED&from=2026-12-05&to=2026-12-06&sort=-plannedCost"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/business-trips?from=2026-12-05")).andExpect(status().isBadRequest());
        mvc.perform(delete("/business-trips/" + t.getId())).andExpect(status().isNoContent());
    }
}
