package com.example.MovieBooking.screen.repository;

import com.example.MovieBooking.screen.entity.Screen;
import com.example.MovieBooking.screen.enums.AudioType;
import com.example.MovieBooking.screen.enums.ScreenStatus;
import com.example.MovieBooking.screen.enums.ScreenType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ScreenRepository
        extends JpaRepository<Screen, Long> {

    boolean existsByTheaterIdAndNameIgnoreCase(
            Long theaterId,
            String name
    );
//    boolean existsByIdAndTheaterId(
//            Long id,
//            Long theaterId
//    );

    List<Screen> findByTheaterId(
            Long theaterId
    );

    List<Screen> findByTheaterIdAndStatus(
            Long theaterId,
            ScreenStatus status
    );

    List<Screen> findByTheaterIdAndScreenType(
            Long theaterId,
            ScreenType screenType
    );

    List<Screen> findByTheaterIdAndAudioType(
            Long theaterId,
            AudioType audioType
    );

    List<Screen> findByTheaterIdAndScreenTypeAndAudioType(
            Long theaterId,
            ScreenType screenType,
            AudioType audioType
    );

    List<Screen> findByTheaterIdAndScreenTypeAndAudioTypeAndStatus(
            Long theaterId,
            ScreenType screenType,
            AudioType audioType,
            ScreenStatus status
    );

    List<Screen> findByStatus(
            ScreenStatus status
    );

    @Query("""
        SELECT DISTINCT s.theater.id
        FROM Screen s
        WHERE (:screenType IS NULL OR s.screenType = :screenType)
          AND (:audioType IS NULL OR s.audioType = :audioType)
          AND (:status IS NULL OR s.status = :status)
    """)
    List<Long> findTheaterIdsByFilters(
            @Param("screenType") ScreenType screenType,
            @Param("audioType") AudioType audioType,
            @Param("status") ScreenStatus status
    );
}
