package com.example.MovieBooking.theater.dto;


import com.example.MovieBooking.theater.entity.ManagerDetails;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateTheaterRequest(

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
        String description,

//        @NotNull(message = "Manager ID is required")
//        Long managerId,
        ManagerDetails manager,

        Boolean cancellationAllowed,

        @Min(value = 0, message = "Cancellation deadline cannot be negative")
        Integer cancellationDeadlineMinutes,

        @DecimalMin(value = "0.00")
        @DecimalMax(value = "100.00")
        BigDecimal refundPercentage
) {
}