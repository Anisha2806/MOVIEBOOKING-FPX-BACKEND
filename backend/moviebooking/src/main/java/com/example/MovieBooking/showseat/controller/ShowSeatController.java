package com.example.MovieBooking.showseat.controller;

import com.example.MovieBooking.showseat.dto.response.ShowSeatResponse;
import com.example.MovieBooking.showseat.service.ShowSeatService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shows")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
public class ShowSeatController {

    private final ShowSeatService showSeatService;


   
    // GET SEATS FOR A SHOW
   

    @GetMapping("/{showId}/seats")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<ShowSeatResponse>> getShowSeats(
            @PathVariable Long showId
    ) {

        return ResponseEntity.ok(
                showSeatService.getSeatsByShowId(showId)
        );
    }
}