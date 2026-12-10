package com.example.MovieBooking.booking.entity;

import com.example.MovieBooking.booking.enums.BookingStatus;
import com.example.MovieBooking.common.BaseEntity;
import com.example.MovieBooking.show.entity.Show;
import com.example.MovieBooking.user.entity.User;
import jakarta.persistence.Entity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "bookings",
        indexes = {
                @Index(
                        name = "idx_booking_user",
                        columnList = "user_id"
                ),
                @Index(
                        name = "idx_booking_show",
                        columnList = "show_id"
                ),
                @Index(
                        name = "idx_booking_status",
                        columnList = "status"
                )
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_booking_reference",
                        columnNames = "booking_reference"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "booking_reference",
            nullable = false,
            unique = true,
            length = 30
    )
    private String bookingReference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false
    )
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "show_id",
            nullable = false
    )
    private Show show;

    @Column(
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal subtotal;

    @Column(
            name = "convenience_fee",
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal convenienceFee;

    @Column(
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal tax;

    @Column(
            name = "total_amount",
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal totalAmount;

    @Column(
            name = "cancellation_allowed",
            nullable = false
    )
    private Boolean cancellationAllowed;

    @Column(
            name = "cancellation_deadline_minutes",
            nullable = false
    )
    private Integer cancellationDeadlineMinutes;

    @Column(
            name = "refund_percentage",
            nullable = false,
            precision = 5,
            scale = 2
    )
    private BigDecimal refundPercentage;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 30
    )
    @Builder.Default
    private BookingStatus status = BookingStatus.PENDING;

    @OneToMany(
            mappedBy = "booking",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<BookingSeat> bookingSeats = new ArrayList<>();

    @Column(nullable = false, unique = true)
    private String sellerOrderNo;
}
