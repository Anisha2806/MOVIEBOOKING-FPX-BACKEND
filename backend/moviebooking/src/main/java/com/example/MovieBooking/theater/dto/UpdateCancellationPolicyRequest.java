package com.example.MovieBooking.theater.dto;


import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateCancellationPolicyRequest(

        @NotNull(message = "Cancellation allowed is required")
        Boolean cancellationAllowed,

        @NotNull(message = "Cancellation deadline is required")
        @Min(value = 0, message = "Deadline cannot be negative")
        Integer cancellationDeadlineMinutes,

        @NotNull(message = "Refund percentage is required")
        @DecimalMin(value = "0.00")
        @DecimalMax(value = "100.00")
        BigDecimal refundPercentage
) {
}