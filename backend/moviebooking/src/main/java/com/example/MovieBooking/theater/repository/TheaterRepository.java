package com.example.MovieBooking.theater.repository;

import com.example.MovieBooking.theater.entity.Theater;
import com.example.MovieBooking.theater.enums.TheaterStatus;
import com.example.MovieBooking.user.entity.Manager;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TheaterRepository extends JpaRepository<Theater, Long> {

    List<Theater> findByStatus(TheaterStatus status);

    List<Theater> findByCityIgnoreCase(String city);

    boolean existsByNameIgnoreCaseAndCityIgnoreCase(
            String name,
            String city
    );
}