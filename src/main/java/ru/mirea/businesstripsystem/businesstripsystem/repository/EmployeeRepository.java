package ru.mirea.businesstripsystem.businesstripsystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ru.mirea.businesstripsystem.businesstripsystem.model.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query(
            """
                    select count(e) > 0
                    from Employee e
                    where lower(e.email)=lower(:email)
                    and (:excludedId is null or e.id<>:excludedId)
                    """)
    boolean existsByEmail(@Param("email") String email, @Param("excludedId") Long excludedId);

    @Query("select distinct e.department from Employee e order by e.department")
    List<String> findAllDepartments();

    @Query("""
            select e from Employee e
            where exists (
                select 1 from Accommodation a
                where a.trip.employee = e and lower(a.hotelName) = lower(:hotelName)
            )
            order by e.id
            """)
    List<Employee> findByHotelName(@Param("hotelName") String hotelName);

    @Query("select e from Employee e where lower(e.department)=lower(:department) order by e.id")
    List<Employee> findByDepartment(@Param("department") String department);

    @Query(" select distinct e from TransportTicket t join t.trip trip join trip.employee e where lower(t.arrivalPlace)=lower(:city) order by e.id ")
    List<Employee> findByKazan(@Param("city") String city);
}
