package com.example.MovieBooking.booking.entity;
import com.example.MovieBooking.common.BaseEntity;

import com.example.MovieBooking.showseat.entity.ShowSeat;
import jakarta.persistence.Entity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
@Entity
@Table(
        name = "booking_seats",
        indexes = {
                @Index(
                        name = "idx_booking_seat_booking",
                        columnList = "booking_id"
                ),
                @Index(
                        name = "idx_booking_seat_show_seat",
                        columnList = "show_seat_id"
                )
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_booking_show_seat",
                        columnNames = {
                                "booking_id",
                                "show_seat_id"
                        }
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingSeat extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "booking_id",
            nullable = false
    )
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "show_seat_id",
            nullable = false
    )
    private ShowSeat showSeat;

    @Column(
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal price;
}