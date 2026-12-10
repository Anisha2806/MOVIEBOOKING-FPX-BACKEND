package com.example.MovieBooking.user.dto.response;



public record ManagerResponse(

        Long id,
        Long userId,
        String firstName,
        String lastName,

        String email,
        String phone,
        Long theaterId,
        String theaterName
) {
}
