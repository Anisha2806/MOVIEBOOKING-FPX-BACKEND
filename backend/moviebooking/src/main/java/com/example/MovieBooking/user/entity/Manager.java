package com.example.MovieBooking.user.entity;

import com.example.MovieBooking.common.BaseEntity;
import com.example.MovieBooking.theater.entity.Theater;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "managers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Manager extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true
    )
    private User user;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "theater_id",
            unique = true
    )
    private Theater theater;
}