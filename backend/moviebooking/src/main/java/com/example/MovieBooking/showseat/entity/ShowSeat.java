package com.example.MovieBooking.showseat.entity;

import com.example.MovieBooking.common.BaseEntity;
import com.example.MovieBooking.seat.entity.Seat;
import com.example.MovieBooking.show.entity.Show;
import com.example.MovieBooking.showseat.enums.ShowSeatStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "show_seats",
        indexes = {
                @Index(
                        name = "idx_show_seat_show",
                        columnList = "show_id"
                ),
                @Index(
                        name = "idx_show_seat_seat",
                        columnList = "seat_id"
                ),
                @Index(
                        name = "idx_show_seat_status",
                        columnList = "status"
                ),
                @Index(
                        name = "idx_show_seat_lock_until",
                        columnList = "lock_until"
                )
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_show_seat",
                        columnNames = {"show_id", "seat_id"}
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShowSeat extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "show_id",
            nullable = false
    )
    private Show show;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "seat_id",
            nullable = false
    )
    private Seat seat;


    @Column(
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal price;


    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    @Builder.Default
    private ShowSeatStatus status = ShowSeatStatus.AVAILABLE;


    @Column(
            name = "locked_by"
    )
    private Long lockedBy;


    @Column(
            name = "lock_until"
    )
    private LocalDateTime lockUntil;
}