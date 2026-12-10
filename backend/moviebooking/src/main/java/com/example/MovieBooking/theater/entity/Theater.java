package com.example.MovieBooking.theater.entity;

import com.example.MovieBooking.common.BaseEntity;
import com.example.MovieBooking.screen.entity.Screen;
import com.example.MovieBooking.theater.enums.TheaterStatus;
import com.example.MovieBooking.user.entity.Manager;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "theaters",
        indexes = {
                @Index(name = "idx_theater_city", columnList = "city"),
                @Index(name = "idx_theater_status", columnList = "status")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Theater extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 300)
    private String address;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(nullable = false, length = 20)
    private String postalCode;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TheaterStatus status = TheaterStatus.ACTIVE;

    @Column(nullable = false)
    @Builder.Default
    private Boolean cancellationAllowed = true;

    @Column(nullable = false)
    @Builder.Default
    private Integer cancellationDeadlineMinutes = 120;

    @Column(
            nullable = false,
            precision = 5,
            scale = 2
    )
    @Builder.Default
    private BigDecimal refundPercentage =
            BigDecimal.valueOf(100.00);

    @OneToOne(
            mappedBy = "theater",
            fetch = FetchType.LAZY
    )
    private Manager manager;

    @OneToMany(
            mappedBy = "theater",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    private List<Screen> screens = new ArrayList<>();
}