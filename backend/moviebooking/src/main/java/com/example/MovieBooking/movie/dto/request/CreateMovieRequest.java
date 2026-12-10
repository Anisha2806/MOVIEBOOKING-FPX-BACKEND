package com.example.MovieBooking.movie.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CreateMovieRequest(

        @NotBlank
        @Size(max = 200)
        String title,

        @NotBlank
        String description,

        @NotBlank
        @Size(max = 50)
        String language,

        @NotBlank
        @Size(max = 100)
        String genre,

        @NotNull
        @Min(1)
        Integer durationMinutes,

        @NotBlank
        @Size(max = 20)
        String certification,

        @NotNull
        LocalDateTime releaseDate,

        @Size(max = 500)
        String posterUrl,

        @Size(max = 500)
        String trailerUrl
) {
}
