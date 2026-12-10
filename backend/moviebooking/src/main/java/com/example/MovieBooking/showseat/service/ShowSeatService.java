package com.example.MovieBooking.showseat.service;

import com.example.MovieBooking.seat.enums.SeatCategory;
import com.example.MovieBooking.showseat.dto.response.ShowSeatResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface ShowSeatService {

    void generateShowSeats(
            Long showId,
            Map<SeatCategory, BigDecimal> seatPrices
    );

    List<ShowSeatResponse> getSeatsByShowId(
            Long showId
    );
}