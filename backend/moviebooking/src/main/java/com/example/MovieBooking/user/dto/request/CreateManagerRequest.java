

package com.example.MovieBooking.user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateManagerRequest(

        @NotBlank
        @Size(max = 50)
        String firstName,

        @NotBlank
        @Size(max = 50)
        String lastName,



        @NotBlank
        @Email
        @Size(max = 150)
        String email,

        @NotBlank
        @Pattern(regexp = "^[0-9]{10}$")
        String phone,

        @NotBlank
        @Size(min = 8, max = 100)
        String password
) {
}