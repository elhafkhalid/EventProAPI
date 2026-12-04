package com.ex.eventpro_api.event.internal.repository;

import com.ex.eventpro_api.event.internal.entity.Event;
import com.ex.eventpro_api.event.internal.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByStatus(EventStatus status);

    @Query(value = "select e.* from events e " +
            "join ticket_categories_per_event tcpe on e.id = tcpe.event_id " +
            "join ticket_categories tc on tcpe.category_id = tc.id " +
            "join reservation_lines rl on tcpe.id = rl.ticket_categories_per_event_id " +
            "join reservations r on rl.reservation_id = r.id " +
            "where e.status = 'PUBLISHED' " +
            "AND e.capacity >= :capaciteMin " +
            "AND tc.name = :categName " +
            "group by e.id " +
            "having count (DISTINCT r.id) > :reservationsMin", nativeQuery = true)

    List<Event> findEventsBystatusAndCateg(
            @Param("capaciteMin") int capaciteMin,
            @Param("reservationsMin") int reservationsMin,
            @Param("categName") String categName
    );
}