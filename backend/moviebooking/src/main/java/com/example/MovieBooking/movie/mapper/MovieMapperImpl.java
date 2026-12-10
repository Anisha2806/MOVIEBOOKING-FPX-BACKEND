package com.example.MovieBooking.movie.mapper;

import com.example.MovieBooking.movie.dto.request.CreateMovieRequest;
import com.example.MovieBooking.movie.dto.request.UpdateMovieRequest;
import com.example.MovieBooking.movie.dto.response.MovieResponse;
import com.example.MovieBooking.movie.entity.Movie;
import org.springframework.stereotype.Component;

@Component
public class MovieMapperImpl implements MovieMapper {

    @Override
    public Movie toEntity(CreateMovieRequest request) {

        return Movie.builder()
                .title(request.title().trim())
                .description(request.description().trim())
                .language(request.language().trim())
                .genre(request.genre().trim())
                .durationMinutes(request.durationMinutes())
                .certification(request.certification().trim())
                .releaseDate(request.releaseDate())
                .posterUrl(request.posterUrl())
                .trailerUrl(request.trailerUrl())
                .build();
    }

    public void updateEntity(
            Movie movie,
            UpdateMovieRequest request
    ) {

        movie.setTitle(request.title().trim());
        movie.setDescription(request.description().trim());
        movie.setLanguage(request.language().trim());
        movie.setGenre(request.genre().trim());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setCertification(request.certification().trim());
        movie.setReleaseDate(request.releaseDate());
        movie.setPosterUrl(request.posterUrl());
        movie.setTrailerUrl(request.trailerUrl());
    }

    @Override
    public MovieResponse toResponse(Movie movie) {

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getLanguage(),
                movie.getGenre(),
                movie.getDurationMinutes(),
                movie.getCertification(),
                movie.getReleaseDate(),
                movie.getPosterUrl(),
                movie.getTrailerUrl(),
                movie.getStatus(),
                null,
                movie.getCreatedAt(),
                movie.getUpdatedAt()
        );
    }
}