package com.example.MovieBooking.booking.scheduler;

import com.example.MovieBooking.booking.service.BookingExpirationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingExpirationScheduler {

    private final BookingExpirationService bookingExpirationService;

    @Scheduled(fixedDelay = 30_000)
    public void expireBookings() {

        log.debug("Running booking expiration job");

        bookingExpirationService.expirePendingBookings();
    }
}