package com.example.MovieBooking.movie.service;

import com.example.MovieBooking.movie.dto.request.CreateMovieRequest;
import com.example.MovieBooking.movie.dto.request.UpdateMovieRequest;
import com.example.MovieBooking.movie.dto.response.MovieResponse;
import com.example.MovieBooking.movie.enums.MovieStatus;

import java.util.List;

public interface MovieService {

    MovieResponse createMovie(CreateMovieRequest request);

    MovieResponse getMovieById(Long id);

    List<MovieResponse> getAllMovies();

    List<MovieResponse> getMoviesByStatus(MovieStatus status);

    List<MovieResponse> searchMovies(String title);

    MovieResponse updateMovie(Long id, UpdateMovieRequest request);

    void updateMovieStatus(Long id, MovieStatus status);
}
