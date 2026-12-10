package com.example.MovieBooking.show.repository;


import com.example.MovieBooking.show.entity.Show;
import com.example.MovieBooking.show.enums.ShowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowRepository
        extends JpaRepository<Show, Long> {

    List<Show> findByScreenId(
            Long screenId
    );

    List<Show> findByMovieId(
            Long movieId
    );

    List<Show> findByScreenIdAndStatus(
            Long screenId,
            ShowStatus status
    );

    List<Show> findByStatus(
            ShowStatus status
    );

    @Query("""
        SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
        FROM Show s
        WHERE s.screen.id = :screenId
          AND s.status <> com.example.MovieBooking.show.enums.ShowStatus.CANCELLED
          AND s.startTime < :endTime
          AND s.endTime > :startTime
    """)
    boolean existsOverlappingShow(
            @Param("screenId") Long screenId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );


    @Query("""
        SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
        FROM Show s
        WHERE s.screen.id = :screenId
          AND s.id <> :showId
          AND s.status <> com.example.MovieBooking.show.enums.ShowStatus.CANCELLED
          AND s.startTime < :endTime
          AND s.endTime > :startTime
    """)
    boolean existsOverlappingShowForUpdate(
            @Param("screenId") Long screenId,
            @Param("showId") Long showId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}
