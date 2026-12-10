package com.example.MovieBooking.movie.dto.response;

import com.example.MovieBooking.movie.enums.MovieStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record MovieResponse(

        Long id,
        String title,
        String description,
        String language,
        String genre,
        Integer durationMinutes,
        String certification,
        LocalDateTime releaseDate,
        String posterUrl,
        String trailerUrl,
        MovieStatus status,
        String displayStatus,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}
