package ru.mirea.businesstripsystem.businesstripsystem.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ru.mirea.businesstripsystem.businesstripsystem.model.BusinessTrip;
import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatus;

public interface BusinessTripRepository extends JpaRepository<BusinessTrip, Long> {

    @Query(
            """
                    select t
                    from BusinessTrip t
                    where lower(t.destination) like lower(concat('%', :query, '%'))
                    """)
    List<BusinessTrip> searchByDestination(@Param("query") String query);

    @Query(
            """
                    select t
                    from BusinessTrip t
                    where lower(t.employee.fullName) like lower(concat('%', :query, '%'))
                    """)
    List<BusinessTrip> searchByEmployee(@Param("query") String query);

    List<BusinessTrip> findByStatus(TripStatus status);

    @Query("select t from BusinessTrip t where t.startDate<=:to and t.endDate>=:from")
    List<BusinessTrip> findByDateRange(@Param("from") LocalDate from, @Param("to") LocalDate to);

    boolean existsByEmployeeId(long employeeId);
}
