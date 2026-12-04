package com.ex.eventpro_api.reservation.internal.repository;

import com.ex.eventpro_api.reservation.internal.entity.Reservation;
import com.ex.eventpro_api.reservation.internal.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByStatusAndExpirationDateBefore(ReservationStatus status, LocalDateTime date);

    List<Reservation> findByClientId(Long clientId);

    @Query(value = "select r.* from reservations r " +
            "join users u on r.client_id = u.id " +
            "join reservation_lines rl on r.id = rl.reservation_id " +
            "join ticket_categories_per_event tcpe on rl.ticket_categories_per_event_id = tcpe.id " +
            "join ticket_categories tc on tcpe.category_id = tc.id " +
            "where r.status = 'CONFIRMED' " +
            "AND u.email = :email " +
            "AND rl.quantity >= :quantityMin " +
            "AND tc.name = :categName " +
            "AND tcpe.event_id = :eventId", nativeQuery = true)

    List<Reservation> findReservationByEmailAndCateg(
            @Param("email") String email,
            @Param("quantityMin") int quantityMin,
            @Param("categName") String categName,
            @Param("eventId") Long eventId
    );
}
