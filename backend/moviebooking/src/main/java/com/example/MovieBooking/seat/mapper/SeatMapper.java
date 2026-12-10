package com.example.MovieBooking.seat.mapper;

import com.example.MovieBooking.seat.dto.request.CreateSeatRequest;
import com.example.MovieBooking.seat.dto.request.UpdateSeatRequest;
import com.example.MovieBooking.seat.dto.response.SeatResponse;
import com.example.MovieBooking.seat.entity.Seat;
import com.example.MovieBooking.screen.entity.Screen;
import org.springframework.stereotype.Component;

@Component
public class SeatMapper {

    public Seat toEntity(
            CreateSeatRequest request,
            Screen screen
    ) {

        return Seat.builder()
                .screen(screen)
                .rowLabel(request.rowLabel().trim().toUpperCase())
                .seatNumber(request.seatNumber())
                .seatCode(request.seatCode().trim().toUpperCase())
                .category(request.category())
                .build();
    }

    public void updateEntity(
            Seat seat,
            UpdateSeatRequest request
    ) {

        seat.setRowLabel(
                request.rowLabel()
                        .trim()
                        .toUpperCase()
        );

        seat.setSeatNumber(
                request.seatNumber()
        );

        seat.setSeatCode(
                request.seatCode()
                        .trim()
                        .toUpperCase()
        );

        seat.setCategory(
                request.category()
        );
    }

    public SeatResponse toResponse(
            Seat seat
    ) {

        return new SeatResponse(
                seat.getId(),
                seat.getScreen().getId(),
                seat.getRowLabel(),
                seat.getSeatNumber(),
                seat.getSeatCode(),
                seat.getCategory(),
                seat.getStatus(),
                seat.getCreatedAt(),
                seat.getUpdatedAt()
        );
    }
}