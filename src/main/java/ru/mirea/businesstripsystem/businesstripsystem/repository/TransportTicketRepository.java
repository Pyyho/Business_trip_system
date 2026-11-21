package ru.mirea.businesstripsystem.businesstripsystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ru.mirea.businesstripsystem.businesstripsystem.model.TransportTicket;

public interface TransportTicketRepository extends JpaRepository<TransportTicket, Long> {

    List<TransportTicket> findByTripId(long tripId);

    @Query(
            """
                    select count(t) > 0
                    from TransportTicket t
                    where lower(t.ticketNumber)=lower(:number)
                    and (:excludedId is null or t.id<>:excludedId)
                    """)
    boolean existsByTicketNumber(
            @Param("number") String ticketNumber, @Param("excludedId") Long excludedId);
}
