package com.example.MovieBooking.user.repository;


import com.example.MovieBooking.user.entity.Manager;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ManagerRepository extends JpaRepository<Manager, Long> {

    Optional<Manager> findByUserId(Long userId);

    Optional<Manager> findByUserEmailIgnoreCase(String email);

  //  boolean existsByUserId(Long userId);

    Optional<Manager> findByTheaterId(Long theaterId);
    //boolean existsByTheaterId(Long theaterId);
}
