package com.example.MovieBooking.show.dto;

import com.example.MovieBooking.show.enums.ShowStatus;

import java.time.LocalDateTime;

public record ShowResponse(

        Long id,

        Long movieId,

        String movieTitle,

        Long theaterId,

        Long screenId,

        String screenName,

        LocalDateTime startTime,

        LocalDateTime endTime,

        ShowStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt
) {
}
