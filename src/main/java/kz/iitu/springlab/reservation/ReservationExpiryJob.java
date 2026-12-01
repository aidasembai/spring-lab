// LAB13 Sembai Aida IT1-2406-IS | Task 3: variant 6 - reservation expiry, fixedDelay 60 s
package kz.iitu.springlab.reservation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Component
public class ReservationExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(ReservationExpiryJob.class);

    private final ReservationRepository reservations;

    public ReservationExpiryJob(ReservationRepository reservations) {
        this.reservations = reservations;
    }

    // fixedDelay: the job touches the database, so the next run starts 60 s after the previous one finished
    @Scheduled(fixedDelay = 60, timeUnit = TimeUnit.SECONDS)
    public void expireReservations() {
        int expiredNow = reservations.expireOverdue(LocalDateTime.now());
        long stillActive = reservations.countByExpiredFalse();
        log.info("reservation expiry: {} expired now, {} still active (thread {})",
                expiredNow, stillActive, Thread.currentThread().getName());
    }
}