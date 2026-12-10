package com.example.MovieBooking.movie.mapper;

import com.example.MovieBooking.movie.dto.request.CreateMovieRR;
import com.example.MovieBooking.movie.dto.response.MovieRequestResponse;
import com.example.MovieBooking.movie.entity.MovieRequest;
import com.example.MovieBooking.movie.enums.MovieRequestStatus;
import com.example.MovieBooking.user.entity.Manager;
import com.example.MovieBooking.user.entity.User;
import com.example.MovieBooking.theater.entity.Theater;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class MovieRequestMapper {

    public MovieRequest toEntity(
            CreateMovieRR request,
            Manager manager,
            Theater theater
    ) {

        return MovieRequest.builder()
                .manager(manager)
                .theater(theater)
                .title(request.title().trim())
                .description(request.description().trim())
                .language(request.language().trim())
                .genre(request.genre().trim())
                .durationMinutes(request.durationMinutes())
                .certification(request.certification().trim())
                .releaseDate(LocalDate.from(request.releaseDate()))
                .posterUrl(request.posterUrl())
                .trailerUrl(request.trailerUrl())
                .status(MovieRequestStatus.PENDING)
                .build();
    }

    public MovieRequestResponse toResponse(MovieRequest request) {

        return new MovieRequestResponse(
                request.getId(),
                request.getManager().getId(),
                request.getTheater().getId(),
                request.getTitle(),
                request.getDescription(),
                request.getLanguage(),
                request.getGenre(),
                request.getDurationMinutes(),
                request.getCertification(),
                request.getReleaseDate().atStartOfDay(),
                request.getPosterUrl(),
                request.getTrailerUrl(),
                request.getStatus(),
                request.getAdmin() != null
                        ? request.getAdmin().getId()
                        : null,
                request.getAdminComment(),
                request.getReviewedAt(),
                request.getCreatedAt()
        );
    }
}