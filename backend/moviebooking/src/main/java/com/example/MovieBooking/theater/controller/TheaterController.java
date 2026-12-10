package com.example.MovieBooking.theater.controller;

import com.example.MovieBooking.theater.dto.CreateTheaterRequest;
import com.example.MovieBooking.theater.dto.TheaterResponse;
import com.example.MovieBooking.theater.dto.UpdateCancellationPolicyRequest;
import com.example.MovieBooking.theater.dto.UpdateTheaterRequest;
import com.example.MovieBooking.theater.service.TheaterService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/theaters")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
public class TheaterController {

    private final TheaterService theaterService;

    // ADMIN
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TheaterResponse> createTheater(
            @Valid @RequestBody CreateTheaterRequest request
    ) {

        TheaterResponse response =
                theaterService.createTheater(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ADMIN / MANAGER / CUSTOMER
    @GetMapping("/{id}")
   // @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<TheaterResponse> getTheater(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                theaterService.getTheaterById(id)
        );
    }

    // ADMIN
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TheaterResponse>> getAllTheaters() {

        return ResponseEntity.ok(
                theaterService.getAllTheaters()
        );
    }

    // CUSTOMER
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public ResponseEntity<List<TheaterResponse>> getActiveTheaters() {

        return ResponseEntity.ok(
                theaterService.getActiveTheaters()
        );
    }

    // CUSTOMER
    @GetMapping("/city/{city}")
    //@PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public ResponseEntity<List<TheaterResponse>> getTheatersByCity(
            @PathVariable String city
    ) {

        return ResponseEntity.ok(
                theaterService.getTheatersByCity(city)
        );
    }

    // ADMIN
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TheaterResponse> updateTheater(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTheaterRequest request
    ) {

        return ResponseEntity.ok(
                theaterService.updateTheater(id, request)
        );
    }

    // ADMIN
//    @PutMapping("/{id}/manager/{managerId}")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<TheaterResponse> updateManager(
//            @PathVariable Long id,
//            @PathVariable Long managerId
//    ) {
//
//        return ResponseEntity.ok(
//                theaterService.updateManager(id, managerId)
//        );
//    }

    // ADMIN
    @PutMapping("/{id}/cancellation-policy")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TheaterResponse> updateCancellationPolicy(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCancellationPolicyRequest request
    ) {

        return ResponseEntity.ok(
                theaterService.updateCancellationPolicy(id, request)
        );
    }

    // ADMIN
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> activateTheater(
            @PathVariable Long id
    ) {

        theaterService.activateTheater(id);

        return ResponseEntity.noContent().build();
    }

    // ADMIN
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Void> deactivateTheater(
            @PathVariable Long id
    ) {

        theaterService.deactivateTheater(id);

        return ResponseEntity.noContent().build();
    }

    // ADMIN
    @PatchMapping("/{id}/suspend")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> suspendTheater(
            @PathVariable Long id
    ) {

        theaterService.suspendTheater(id);

        return ResponseEntity.noContent().build();
    }
}