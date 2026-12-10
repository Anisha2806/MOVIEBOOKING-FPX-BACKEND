package com.example.MovieBooking.movie.controller;

import com.example.MovieBooking.movie.dto.request.CreateMovieRequest;
import com.example.MovieBooking.movie.dto.request.UpdateMovieRequest;
import com.example.MovieBooking.movie.dto.response.MovieResponse;
import com.example.MovieBooking.movie.enums.MovieStatus;
import com.example.MovieBooking.movie.service.MovieService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
public class MovieController {

    private final MovieService movieService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MovieResponse> createMovie(
            @Valid @RequestBody CreateMovieRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(movieService.createMovie(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<MovieResponse> getMovieById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                movieService.getMovieById(id)
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<MovieResponse>> getAllMovies() {

        return ResponseEntity.ok(
                movieService.getAllMovies()
        );
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<MovieResponse>> getMoviesByStatus(
            @PathVariable MovieStatus status
    ) {

        return ResponseEntity.ok(
                movieService.getMoviesByStatus(status)
        );
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<MovieResponse>> searchMovies(
            @RequestParam String title
    ) {

        return ResponseEntity.ok(
                movieService.searchMovies(title)
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MovieResponse> updateMovie(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMovieRequest request
    ) {

        return ResponseEntity.ok(
                movieService.updateMovie(id, request)
        );
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateMovieStatus(
            @PathVariable Long id,
            @RequestParam MovieStatus status
    ) {

        movieService.updateMovieStatus(id, status);

        return ResponseEntity.noContent().build();
    }
}