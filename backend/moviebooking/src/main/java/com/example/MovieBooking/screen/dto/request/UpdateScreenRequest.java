package com.example.MovieBooking.screen.dto.request;


import com.example.MovieBooking.screen.enums.AudioType;
import com.example.MovieBooking.screen.enums.ScreenType;
import jakarta.validation.constraints.*;

public record UpdateScreenRequest(

        @NotBlank(message = "Screen name is required")
        @Size(max = 100, message = "Screen name cannot exceed 100 characters")
        String name,

        @NotNull(message = "Capacity is required")
        @Min(value = 1, message = "Capacity must be at least 1")
        Integer capacity,

        @NotNull(message = "Screen type is required")
        ScreenType screenType,

        @NotNull(message = "Audio type is required")
        AudioType audioType
) {
}