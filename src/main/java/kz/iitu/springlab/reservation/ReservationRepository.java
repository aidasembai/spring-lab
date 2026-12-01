// LAB13 Sembai Aida IT1-2406-IS | Task 3: reservation repository
package kz.iitu.springlab.reservation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // marks every reservation whose time is over as expired; returns how many rows changed
    @Transactional
    @Modifying
    @Query("update Reservation r set r.expired = true where r.expired = false and r.expiresAt < :now")
    int expireOverdue(@Param("now") LocalDateTime now);

    long countByExpiredFalse();
}