package com.example.MovieBooking.movie.controller;

import com.example.MovieBooking.movie.dto.request.CreateMovieRR;
import com.example.MovieBooking.movie.dto.response.MovieRequestResponse;
import com.example.MovieBooking.movie.enums.MovieRequestStatus;
import com.example.MovieBooking.movie.service.MovieRequestService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movie-requests")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
public class MovieRequestController {

    private final MovieRequestService movieRequestService;

    // MANAGER
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<MovieRequestResponse> createRequest(
            @Valid @RequestBody CreateMovieRR request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(movieRequestService.createRequest(request));
    }

    // MANAGER
    @GetMapping("/my")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<MovieRequestResponse>> getMyRequests() {

        return ResponseEntity.ok(
                movieRequestService.getMyRequests()
        );
    }

    // MANAGER
    @GetMapping("/my/status/{status}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<MovieRequestResponse>> getMyRequestsByStatus(
            @PathVariable MovieRequestStatus status
    ) {

        return ResponseEntity.ok(
                movieRequestService.getMyRequestsByStatus(status)
        );
    }

    // ADMIN
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MovieRequestResponse>> getAllRequests() {

        return ResponseEntity.ok(
                movieRequestService.getAllRequests()
        );
    }

    // ADMIN
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MovieRequestResponse>> getRequestsByStatus(
            @PathVariable MovieRequestStatus status
    ) {

        return ResponseEntity.ok(
                movieRequestService.getRequestsByStatus(status)
        );
    }

    // ADMIN / MANAGER
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<MovieRequestResponse> getRequestById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                movieRequestService.getRequestById(id)
        );
    }

    // ADMIN
    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MovieRequestResponse> approveRequest(
            @PathVariable Long id,
            @RequestParam(required = false) String adminComment
    ) {

        return ResponseEntity.ok(
                movieRequestService.approveRequest(
                        id,
                        adminComment
                )
        );
    }

    // ADMIN
    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MovieRequestResponse> rejectRequest(
            @PathVariable Long id,
            @RequestParam(required = false) String adminComment
    ) {

        return ResponseEntity.ok(
                movieRequestService.rejectRequest(
                        id,
                        adminComment
                )
        );
    }
}