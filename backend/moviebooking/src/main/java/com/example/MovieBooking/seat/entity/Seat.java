package com.example.MovieBooking.seat.entity;



import com.example.MovieBooking.common.BaseEntity;
import com.example.MovieBooking.screen.entity.Screen;
import com.example.MovieBooking.seat.enums.SeatCategory;
import com.example.MovieBooking.seat.enums.SeatStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "seats",
        indexes = {
                @Index(
                        name = "idx_seat_screen",
                        columnList = "screen_id"
                ),
                @Index(
                        name = "idx_seat_status",
                        columnList = "status"
                )
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_seat_screen_code",
                        columnNames = {"screen_id", "seat_code"}
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Seat extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "screen_id",
            nullable = false
    )
    private Screen screen;

    @Column(
            name = "row_label",
            nullable = false,
            length = 10
    )
    private String rowLabel;

    @Column(
            name = "seat_number",
            nullable = false
    )
    private Integer seatNumber;

    @Column(
            name = "seat_code",
            nullable = false,
            length = 20
    )
    private String seatCode;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    private SeatCategory category;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    @Builder.Default
    private SeatStatus status = SeatStatus.ACTIVE;
}
