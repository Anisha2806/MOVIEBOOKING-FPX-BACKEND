package com.example.MovieBooking.seat.controller;

import com.example.MovieBooking.seat.dto.request.CreateSeatRequest;
import com.example.MovieBooking.seat.dto.request.GenerateSeatsRequest;
import com.example.MovieBooking.seat.dto.request.UpdateSeatRequest;
import com.example.MovieBooking.seat.dto.response.SeatResponse;
import com.example.MovieBooking.seat.enums.SeatCategory;
import com.example.MovieBooking.seat.enums.SeatStatus;
import com.example.MovieBooking.seat.service.SeatService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/seats")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
public class SeatController {

    private final SeatService seatService;


   
    // CREATE SEAT
   

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<SeatResponse> createSeat(
            @Valid @RequestBody CreateSeatRequest request
    ) {

        SeatResponse response = seatService.createSeat(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


   
    // GET SEAT BY ID
   

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<SeatResponse> getSeatById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                seatService.getSeatById(id)
        );
    }


   
    // GET ALL SEATS
   

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<SeatResponse>> getAllSeats() {

        return ResponseEntity.ok(
                seatService.getAllSeats()
        );
    }


   
    // GET SEATS BY SCREEN
   

    @GetMapping("/screen/{screenId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<SeatResponse>> getSeatsByScreenId(
            @PathVariable Long screenId
    ) {

        return ResponseEntity.ok(
                seatService.getSeatsByScreenId(screenId)
        );
    }


   
    // GET ACTIVE SEATS BY SCREEN
   

    @GetMapping("/screen/{screenId}/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<SeatResponse>> getActiveSeatsByScreenId(
            @PathVariable Long screenId
    ) {

        return ResponseEntity.ok(
                seatService.getActiveSeatsByScreenId(screenId)
        );
    }


   
    // GET SEATS BY SCREEN AND CATEGORY
   

    @GetMapping("/screen/{screenId}/category/{category}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<SeatResponse>> getSeatsByScreenAndCategory(
            @PathVariable Long screenId,
            @PathVariable SeatCategory category
    ) {

        return ResponseEntity.ok(
                seatService.getSeatsByScreenAndCategory(
                        screenId,
                        category
                )
        );
    }


   
    // GET SEATS BY SCREEN AND STATUS
   

    @GetMapping("/screen/{screenId}/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<SeatResponse>> getSeatsByScreenAndStatus(
            @PathVariable Long screenId,
            @PathVariable SeatStatus status
    ) {

        return ResponseEntity.ok(
                seatService.getSeatsByScreenAndStatus(
                        screenId,
                        status
                )
        );
    }


   
    // UPDATE SEAT
   

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<SeatResponse> updateSeat(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSeatRequest request
    ) {

        return ResponseEntity.ok(
                seatService.updateSeat(
                        id,
                        request
                )
        );
    }


   
    // ACTIVATE SEAT
   

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> activateSeat(
            @PathVariable Long id
    ) {

        seatService.activateSeat(id);

        return ResponseEntity.noContent().build();
    }


   
    // BLOCK SEAT
   

    @PatchMapping("/{id}/block")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> blockSeat(
            @PathVariable Long id
    ) {

        seatService.blockSeat(id);

        return ResponseEntity.noContent().build();
    }
    @PostMapping(
            "/theaters/{theaterId}/screens/{screenId}/seats/generate"
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<SeatResponse>> generateSeats(
            @PathVariable Long theaterId,
            @PathVariable Long screenId,
            @Valid @RequestBody GenerateSeatsRequest request
    ) {

        List<SeatResponse> seats =
                seatService.generateSeats(
                        theaterId,
                        screenId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(seats);
    }
}
