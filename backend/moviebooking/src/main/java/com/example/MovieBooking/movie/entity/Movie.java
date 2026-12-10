package com.example.MovieBooking.movie.entity;
import com.example.MovieBooking.common.BaseEntity;
import com.example.MovieBooking.movie.enums.MovieStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "movies",
        indexes = {
                @Index(name = "idx_movie_title", columnList = "title"),
                @Index(name = "idx_movie_language", columnList = "language"),
                @Index(name = "idx_movie_genre", columnList = "genre"),
                @Index(name = "idx_movie_status", columnList = "status")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Movie extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            nullable = false,
            length = 200
    )
    private String title;

    @Column(
            nullable = false,
            //why text instead of varchar is when we dont know the size of description and if the size is unpredictable then we can use TEXT
            // Text is much suitable for description columns instead of writing varchar(500) or varchar(1000)t.TEXT doesnt require length

            columnDefinition = "TEXT"

    )
    private String description;

    @Column(
            nullable = false,
            length = 50
    )
    private String language;

    @Column(
            nullable = false,
            length = 100
    )
    private String genre;

    @Column(
            nullable = false
    )
    private Integer durationMinutes;

    @Column(
            nullable = false,
            length = 20
    )
    private String certification;

    @Column(
            nullable = false
    )
    private LocalDateTime releaseDate;

    @Column(
            length = 500
    )
    private String posterUrl;

    @Column(
            length = 500
    )
    private String trailerUrl;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MovieStatus status = MovieStatus.ACTIVE;


}