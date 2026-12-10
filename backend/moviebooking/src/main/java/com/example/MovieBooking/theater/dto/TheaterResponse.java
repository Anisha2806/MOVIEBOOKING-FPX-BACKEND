package com.example.MovieBooking.theater.dto;

import com.example.MovieBooking.theater.enums.TheaterStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TheaterResponse(

        Long id,
        String name,
        String address,
        String city,
        String state,
        String postalCode,
        String phone,
        String description,
        TheaterStatus status,
        Long managerId,
        String managerName,
        Boolean cancellationAllowed,
        Integer cancellationDeadlineMinutes,
        BigDecimal refundPercentage,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}