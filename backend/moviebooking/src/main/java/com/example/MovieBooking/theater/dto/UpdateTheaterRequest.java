package com.example.MovieBooking.theater.dto;


import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateTheaterRequest(

        @NotBlank(message = "Theater name is required")
        @Size(max = 150)
        String name,

        @NotBlank(message = "Address is required")
        @Size(max = 300)
        String address,

        @NotBlank(message = "City is required")
        @Size(max = 100)
        String city,

        @NotBlank(message = "State is required")
        @Size(max = 100)
        String state,

        @NotBlank(message = "Postal code is required")
        @Size(max = 20)
        String postalCode,

        @NotBlank(message = "Phone number is required")
        @Size(max = 20)
        String phone,

        @Size(max = 500)
        String description
) {
}