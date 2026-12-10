package com.example.MovieBooking.movie.repository;

import com.example.MovieBooking.movie.entity.Movie;
import com.example.MovieBooking.movie.enums.MovieStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByStatus(MovieStatus status);

    List<Movie> findByTitleContainingIgnoreCase(String title);

    boolean existsByTitleIgnoreCase(String title);
}