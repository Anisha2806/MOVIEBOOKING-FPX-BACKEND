package com.example.MovieBooking.movie.dto.response;

import com.example.MovieBooking.movie.enums.MovieRequestStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record MovieRequestResponse(

        Long id,
        Long managerId,
        Long theaterId,
        String title,
        String description,
        String language,
        String genre,
        Integer durationMinutes,
        String certification,
        LocalDateTime releaseDate,
        String posterUrl,
        String trailerUrl,
        MovieRequestStatus status,
        Long adminId,
        String adminComment,
        LocalDateTime reviewedAt,
        LocalDateTime createdAt
) {
}