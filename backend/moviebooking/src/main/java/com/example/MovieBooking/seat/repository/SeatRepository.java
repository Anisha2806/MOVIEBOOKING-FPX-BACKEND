package com.example.MovieBooking.seat.repository;

import com.example.MovieBooking.seat.entity.Seat;
import com.example.MovieBooking.seat.enums.SeatCategory;
import com.example.MovieBooking.seat.enums.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository
        extends JpaRepository<Seat, Long> {

    boolean existsByScreen_IdAndSeatCodeIgnoreCase(
            Long screenId,
            String seatCode
    );

    boolean existsByScreen_IdAndRowLabelIgnoreCaseAndSeatNumber(
            Long screenId,
            String rowLabel,
            Integer seatNumber
    );


    List<Seat> findByScreen_Id(
            Long screenId
    );

    List<Seat> findByScreen_IdAndStatus(
            Long screenId,
            SeatStatus status
    );

    List<Seat> findByScreen_IdAndCategory(
            Long screenId,
            SeatCategory category
    );

//    List<Seat> findByScreen_IdAndCategoryAndStatus(
//            Long screenId,
//            SeatCategory category,
//            SeatStatus status
//    );
//
//    List<Seat> findByStatus(
//            SeatStatus status
//    );

    boolean existsByScreen_IdAndSeatCodeIgnoreCaseAndIdNot(
            Long screenId,
            String seatCode,
            Long id
    );

    boolean existsByScreen_IdAndRowLabelIgnoreCaseAndSeatNumberAndIdNot(
            Long screenId,
            String rowLabel,
            Integer seatNumber,
            Long id
    );
}