package com.example.MovieBooking.movie.repository;

import com.example.MovieBooking.movie.entity.MovieRequest;
import com.example.MovieBooking.movie.enums.MovieRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRequestRepository
        extends JpaRepository<MovieRequest, Long> {

    List<MovieRequest> findByStatus(MovieRequestStatus status);

    List<MovieRequest> findByManagerId(Long managerId);

    List<MovieRequest> findByManagerIdAndStatus(
            Long managerId,
            MovieRequestStatus status
    );

//    List<MovieRequest> findByTheaterId(Long theaterId);
//
//    List<MovieRequest> findByTheaterIdAndStatus(
//            Long theaterId,
//            MovieRequestStatus status
//    );

    boolean existsByManagerIdAndTheaterIdAndTitleIgnoreCaseAndStatus(
            Long managerId,
            Long theaterId,
            String title,
            MovieRequestStatus status
    );
}