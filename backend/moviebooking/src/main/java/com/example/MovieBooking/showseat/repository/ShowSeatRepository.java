package com.example.MovieBooking.showseat.repository;

import com.example.MovieBooking.showseat.entity.ShowSeat;
import com.example.MovieBooking.showseat.enums.ShowSeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShowSeatRepository
        extends JpaRepository<ShowSeat, Long> {

    List<ShowSeat> findByShowId(
            Long showId
    );

    List<ShowSeat> findByShowIdAndStatus(
            Long showId,
            ShowSeatStatus status
    );

    boolean existsByShowIdAndSeatId(
            Long showId,
            Long seatId
    );


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT ss
    FROM ShowSeat ss
    WHERE ss.id = :showSeatId
      AND ss.show.id = :showId
""")
    Optional<ShowSeat> findByIdAndShowIdForUpdate(
            @Param("showSeatId") Long showSeatId,
            @Param("showId") Long showId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ss FROM ShowSeat ss WHERE ss.id = :showSeatId")
    Optional<ShowSeat> findByIdForUpdate(
            @Param("showSeatId") Long showSeatId
    );
}