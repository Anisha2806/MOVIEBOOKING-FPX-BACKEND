package com.example.MovieBooking.movie.mapper;

import com.example.MovieBooking.movie.dto.request.CreateMovieRequest;
import com.example.MovieBooking.movie.dto.response.MovieResponse;
import com.example.MovieBooking.movie.entity.Movie;

public interface MovieMapper {

    Movie toEntity(CreateMovieRequest request);

    MovieResponse toResponse(Movie movie);
}