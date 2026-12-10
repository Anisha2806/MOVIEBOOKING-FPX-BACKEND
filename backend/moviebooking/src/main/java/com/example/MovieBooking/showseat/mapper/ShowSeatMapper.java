package com.example.MovieBooking.showseat.mapper;

import com.example.MovieBooking.showseat.dto.response.ShowSeatResponse;
import com.example.MovieBooking.showseat.entity.ShowSeat;
import org.springframework.stereotype.Component;

@Component
public class ShowSeatMapper {

    public ShowSeatResponse toResponse(
            ShowSeat showSeat
    ) {

        return new ShowSeatResponse(
                showSeat.getId(),
                showSeat.getShow().getId(),
                showSeat.getSeat().getId(),
                showSeat.getSeat().getRowLabel(),
                showSeat.getSeat().getSeatNumber(),
                showSeat.getSeat().getSeatCode(),
                showSeat.getSeat().getCategory(),
                showSeat.getPrice(),
                showSeat.getStatus(),
                showSeat.getLockUntil()
        );
    }
}