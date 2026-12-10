package com.example.MovieBooking.movie.service.impl;

import com.example.MovieBooking.exception.ResourceConflictException;
import com.example.MovieBooking.exception.ResourceNotFoundException;
import com.example.MovieBooking.movie.dto.request.CreateMovieRequest;
import com.example.MovieBooking.movie.dto.request.UpdateMovieRequest;
import com.example.MovieBooking.movie.dto.response.MovieResponse;
import com.example.MovieBooking.movie.entity.Movie;
import com.example.MovieBooking.movie.enums.MovieStatus;
import com.example.MovieBooking.movie.mapper.MovieMapperImpl;
import com.example.MovieBooking.movie.repository.MovieRepository;
import com.example.MovieBooking.movie.service.MovieService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;


@Service
@Slf4j
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final MovieMapperImpl movieMapper;

    @Override
    public MovieResponse createMovie(CreateMovieRequest request) {

        if (movieRepository.existsByTitleIgnoreCase(request.title().trim())) {

            log.warn(
                    "Movie creation failed. Movie with title '{}' already exists",
                    request.title()
            );
            throw new ResourceConflictException("A movie with this title already exists");
        }
        Movie movie = movieMapper.toEntity(request);

        movie.setStatus(MovieStatus.ACTIVE);

        Movie savedMovie = movieRepository.save(movie);

        log.info(
                "Movie created successfully. Movie ID: {}, title: {}",
                savedMovie.getId(),
                savedMovie.getTitle()
        );
        return movieMapper.toResponse(savedMovie);


    }

    private String calculateDisplayStatus(LocalDateTime releaseDateTime) {
        //it will calvculate the current date and time
        LocalDateTime now = LocalDateTime.now();

        //if the current date and time is before release date then it will show the display status differently
        //based on the time and date display status will change dynamically
        if (!releaseDateTime.isAfter(now)) {
            return "RUNNING";
        }

        //to find the duration of time between two ranges we can use chrono unit

        LocalDate today = now.toLocalDate();
        LocalDate releaseDate = releaseDateTime.toLocalDate();

        long daysUntilRelease =
                ChronoUnit.DAYS.between(today, releaseDate);

        if (daysUntilRelease == 0) {

            String releaseTime = releaseDateTime.format(
                    DateTimeFormatter.ofPattern("hh:mm a")
            );

            return "TODAY " + releaseTime;
        }
        if (daysUntilRelease == 1) {
            return "TOMORROW";
        }

        //this will calculate the status like this friday this saturday and all
        if (daysUntilRelease <= 3) {

            String dayName = releaseDateTime
                    .getDayOfWeek()
                    .getDisplayName(
                            TextStyle.FULL,
                            Locale.ENGLISH
                    )
                    .toUpperCase();

            return "THIS " + dayName;
        }
return "COMING SOON";
    }

    @Override
    public MovieResponse getMovieById(Long id) {
               Movie movie = findMovie(id);
        return toMovieResponse(movie);
    }


    @Override
    public List<MovieResponse> getAllMovies() {

        log.debug("Fetching all movies");

        List<MovieResponse> movies = movieRepository.findAll()
                .stream()
                .map(this::toMovieResponse)
                .toList();

        log.debug(
                "Successfully fetched {} movies",
                movies.size()
        );

        return movies;
    }


    @Override
    public List<MovieResponse> getMoviesByStatus(
            MovieStatus status
    ) {

        log.debug(
                "Fetching movies by status: {}",
                status
        );

        List<MovieResponse> movies = movieRepository
                .findByStatus(status)
                .stream()
                .map(this::toMovieResponse)
                .toList();

        log.debug(
                "Found {} movies with status: {}",
                movies.size(),
                status
        );

        return movies;
    }


    @Override
    public List<MovieResponse> searchMovies(String title) {

        List<MovieResponse> movies = movieRepository
                .findByTitleContainingIgnoreCase(title.trim())
                .stream()
                .map(this::toMovieResponse)
                .toList();

        log.debug(
                "Found {} movies matching title: '{}'",
                movies.size(),
                title
        );

        return movies;
    }


    @Override
    public MovieResponse updateMovie(
            Long id,
            UpdateMovieRequest request
    ) {
        Movie movie = findMovie(id);

        log.trace(
                "Movie found before update: {}",
                movie
        );

        movieMapper.updateEntity(movie, request);

        log.debug(
                "Movie updated successfully. Movie ID: {}, title: {}",
                movie.getId(),
                movie.getTitle()
        );

        return toMovieResponse(movie);
    }


    @Override
    public void updateMovieStatus(
            Long id,
            MovieStatus status
    ) {

        Movie movie = findMovie(id);

        MovieStatus oldStatus = movie.getStatus();

        movie.setStatus(status);

        log.info(
                "Movie status updated. Movie ID: {}, old status: {}, new status: {}",
                movie.getId(),
                oldStatus,
                status
        );
    }

    private MovieResponse toMovieResponse(Movie movie) {


        MovieResponse response = movieMapper.toResponse(movie);

        String displayStatus =
                calculateDisplayStatus(movie.getReleaseDate());
        return new MovieResponse(
                response.id(),
                response.title(),
                response.description(),
                response.language(),
                response.genre(),
                response.durationMinutes(),
                response.certification(),
                response.releaseDate(),
                response.posterUrl(),
                response.trailerUrl(),
                response.status(),
                displayStatus,
                response.createdAt(),
                response.updatedAt()
        );
    }

    private Movie findMovie(Long id) {

        return movieRepository.findById(id)
                .orElseThrow(() -> {

                    log.warn(
                            "Movie not found with ID: {}",
                            id
                    );

                    return new ResourceNotFoundException(
                            "Movie not found with id: " + id
                    );
                });
    }


}
