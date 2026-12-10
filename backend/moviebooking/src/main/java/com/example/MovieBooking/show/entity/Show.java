package com.example.MovieBooking.show.entity;

import com.example.MovieBooking.common.BaseEntity;
import com.example.MovieBooking.movie.entity.Movie;
import com.example.MovieBooking.screen.entity.Screen;
import com.example.MovieBooking.show.enums.ShowStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "shows",
        indexes = {
                @Index(
                        name = "idx_show_movie",
                        columnList = "movie_id"
                ),
                @Index(
                        name = "idx_show_screen",
                        columnList = "screen_id"
                ),
                @Index(
                        name = "idx_show_screen_start",
                        columnList = "screen_id,start_time"
                ),
                @Index(
                        name = "idx_show_status",
                        columnList = "status"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Show extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "movie_id",
            nullable = false
    )
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "screen_id",
            nullable = false
    )
    private Screen screen;

    @Column(
            name = "start_time",
            nullable = false
    )
    private LocalDateTime startTime;

    @Column(
            name = "end_time",
            nullable = false
    )
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    @Builder.Default
    private ShowStatus status = ShowStatus.SCHEDULED;
}