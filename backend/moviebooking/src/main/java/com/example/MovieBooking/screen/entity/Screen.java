package com.example.MovieBooking.screen.entity;



import com.example.MovieBooking.screen.enums.AudioType;
import com.example.MovieBooking.screen.enums.ScreenStatus;
import com.example.MovieBooking.screen.enums.ScreenType;
import com.example.MovieBooking.common.BaseEntity;
import com.example.MovieBooking.theater.entity.Theater;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "screens",
        indexes = {
                @Index(
                        name = "idx_screen_theater",
                        columnList = "theater_id"
                ),
                @Index(
                        name = "idx_screen_status",
                        columnList = "status"
                )
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_screen_theater_name",
                        columnNames = {"theater_id", "name"}
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Screen extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

   // as the theater table is in another db we cannot use hibernate relations so the screen table will get the theater id from theater service using rest api template GET http://localhost:8080/theaters/{id}
   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(name = "theater_id", nullable = false)
   private Theater theater;

    @Column(
            nullable = false,
            length = 100
    )
    private String name;

    @Column(
            nullable = false
    )
    private Integer capacity;

    @Column(
            name = "screen_type",
            nullable = false,
            length = 50
    )
    private ScreenType screenType;

    @Column(
            name = "audio_type",
            nullable = false,
            length = 50
    )
    private AudioType audioType;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    @Builder.Default
    private ScreenStatus status = ScreenStatus.ACTIVE;
}