package com.library.reservation.task;

import com.library.reservation.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservationTask {

    @Autowired
    private ReservationService reservationService;

    // Run every minute to check for violations
    @Scheduled(cron = "0 * * * * ?")
    public void checkViolations() {
        reservationService.handleViolations();
    }
}
