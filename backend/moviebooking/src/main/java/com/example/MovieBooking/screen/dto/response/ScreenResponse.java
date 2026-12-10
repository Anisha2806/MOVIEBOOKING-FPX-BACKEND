package com.example.MovieBooking.screen.dto.response;


import com.example.MovieBooking.screen.enums.AudioType;
import com.example.MovieBooking.screen.enums.ScreenStatus;
import com.example.MovieBooking.screen.enums.ScreenType;

import java.time.LocalDateTime;

public record ScreenResponse(

        Long id,

        Long theaterId,

        String name,

        Integer capacity,

        ScreenType screenType,

        AudioType audioType,

        ScreenStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt
) {
}