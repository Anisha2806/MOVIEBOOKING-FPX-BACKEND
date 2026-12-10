package com.example.MovieBooking.show.controller;

import com.example.MovieBooking.show.dto.CreateShowRequest;
import com.example.MovieBooking.show.dto.UpdateShowRequest;
import com.example.MovieBooking.show.dto.ShowResponse;
import com.example.MovieBooking.show.enums.ShowStatus;
import com.example.MovieBooking.show.service.ShowService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shows")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
public class ShowController {

    private final ShowService showService;


   
    // CREATE SHOW
   

    @PostMapping(
            "/theaters/{theaterId}/screens/{screenId}"
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ShowResponse> createShow(
            @PathVariable Long theaterId,
            @PathVariable Long screenId,
            @Valid @RequestBody CreateShowRequest request
    ) {

        ShowResponse response =
                showService.createShow(
                        theaterId,
                        screenId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


   
    // GET SHOW BY ID
   

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ShowResponse> getShowById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                showService.getShowById(id)
        );
    }


   
    // GET ALL SHOWS
   

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<ShowResponse>> getAllShows() {

        return ResponseEntity.ok(
                showService.getAllShows()
        );
    }


   
    // GET SHOWS BY SCREEN
   

    @GetMapping(
            "/theaters/{theaterId}/screens/{screenId}"
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<ShowResponse>> getShowsByScreenId(
            @PathVariable Long theaterId,
            @PathVariable Long screenId
    ) {

        return ResponseEntity.ok(
                showService.getShowsByScreenId(
                        theaterId,
                        screenId
                )
        );
    }


   
    // GET SHOWS BY MOVIE
   

    @GetMapping("/movie/{movieId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<ShowResponse>> getShowsByMovieId(
            @PathVariable Long movieId
    ) {

        return ResponseEntity.ok(
                showService.getShowsByMovieId(movieId)
        );
    }


   
    // GET SHOWS BY SCREEN AND STATUS
   

    @GetMapping(
            "/theaters/{theaterId}/screens/{screenId}/status/{status}"
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<ShowResponse>> getShowsByScreenAndStatus(
            @PathVariable Long theaterId,
            @PathVariable Long screenId,
            @PathVariable ShowStatus status
    ) {

        return ResponseEntity.ok(
                showService.getShowsByScreenAndStatus(
                        theaterId,
                        screenId,
                        status
                )
        );
    }


   
    // UPDATE SHOW
   

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ShowResponse> updateShow(
            @PathVariable Long id,
            @Valid @RequestBody UpdateShowRequest request
    ) {

        return ResponseEntity.ok(
                showService.updateShow(
                        id,
                        request
                )
        );
    }


   
    // OPEN SHOW
   

    @PatchMapping("/{id}/open")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> openShow(
            @PathVariable Long id
    ) {

        showService.openShow(id);

        return ResponseEntity.noContent().build();
    }


   
    // CANCEL SHOW
   

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> cancelShow(
            @PathVariable Long id
    ) {

        showService.cancelShow(id);

        return ResponseEntity.noContent().build();
    }


   
    // START SHOW
   

    @PatchMapping("/{id}/start")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> startShow(
            @PathVariable Long id
    ) {

        showService.startShow(id);

        return ResponseEntity.noContent().build();
    }


   
    // COMPLETE SHOW
   

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> completeShow(
            @PathVariable Long id
    ) {

        showService.completeShow(id);

        return ResponseEntity.noContent().build();
    }
}