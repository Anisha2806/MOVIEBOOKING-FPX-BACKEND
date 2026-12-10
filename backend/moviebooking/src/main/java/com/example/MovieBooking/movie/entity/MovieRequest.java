package com.example.MovieBooking.movie.entity;
import com.example.MovieBooking.common.BaseEntity;
import com.example.MovieBooking.theater.entity.Theater;
import com.example.MovieBooking.user.entity.Manager;
import com.example.MovieBooking.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import com.example.MovieBooking.movie.enums.MovieRequestStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "movie_requests",
        indexes = {
                @Index(
                        name = "idx_movie_request_status",
                        columnList = "status"
                ),
                @Index(
                        name = "idx_movie_request_manager",
                        columnList = "manager_id"
                ),
                @Index(
                        name = "idx_movie_request_theater",
                        columnList = "theater_id"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieRequest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "manager_id",
            nullable = false
    )
    private Manager manager;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "theater_id",
            nullable = false
    )
    private Theater theater;

    @Column(
            nullable = false,
            length = 200
    )
    private String title;

    @Column(
            nullable = false,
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

    @Column(nullable = false)
    private Integer durationMinutes;

    @Column(
            nullable = false,
            length = 20
    )
    private String certification;

    @Column(nullable = false)
    private LocalDate releaseDate;

    @Column(length = 500)
    private String posterUrl;

    @Column(length = 500)
    private String trailerUrl;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    @Builder.Default
    private MovieRequestStatus status =
            MovieRequestStatus.PENDING;
//the below is the admin who approves or rejects the request
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private User admin;

    @Column(length = 500)
    private String adminComment;

    private LocalDateTime reviewedAt;


}