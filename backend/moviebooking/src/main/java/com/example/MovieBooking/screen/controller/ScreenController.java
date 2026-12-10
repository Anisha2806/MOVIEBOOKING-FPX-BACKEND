package com.example.MovieBooking.screen.controller;


import com.example.MovieBooking.screen.dto.request.CreateScreenRequest;
import com.example.MovieBooking.screen.dto.request.UpdateScreenRequest;
import com.example.MovieBooking.screen.dto.response.ScreenResponse;
import com.example.MovieBooking.screen.enums.AudioType;
import com.example.MovieBooking.screen.enums.ScreenStatus;
import com.example.MovieBooking.screen.enums.ScreenType;
import com.example.MovieBooking.screen.service.ScreenService;
import com.example.MovieBooking.seat.dto.request.GenerateSeatsRequest;
import com.example.MovieBooking.seat.dto.response.SeatResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/screens")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
public class ScreenController {

    private final ScreenService screenService;

   
    // CREATE SCREEN
   

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ScreenResponse> createScreen(
            @Valid @RequestBody CreateScreenRequest request
    ) {

        ScreenResponse response =
                screenService.createScreen(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

   
    // GET SCREEN BY ID
   

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<ScreenResponse> getScreenById(
            @PathVariable Long id
    ) {

        ScreenResponse response =
                screenService.getScreenById(id);

        return ResponseEntity.ok(response);
    }

   
    // GET ALL SCREENS
   

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<ScreenResponse>> getAllScreens() {

        return ResponseEntity.ok(
                screenService.getAllScreens()
        );
    }

   
    // GET SCREENS BY THEATER
   

    @GetMapping("/theater/{theaterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<ScreenResponse>> getScreensByTheater(
            @PathVariable Long theaterId
    ) {

        return ResponseEntity.ok(
                screenService.getScreensByTheaterId(
                        theaterId
                )
        );
    }

   
    // GET ACTIVE SCREENS BY THEATER
   

    @GetMapping("/theater/{theaterId}/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<ScreenResponse>> getActiveScreensByTheater(
            @PathVariable Long theaterId
    ) {

        return ResponseEntity.ok(
                screenService.getActiveScreensByTheaterId(
                        theaterId
                )
        );
    }

   
    // FILTER BY SCREEN TYPE
   

    @GetMapping("/theater/{theaterId}/type/{screenType}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<ScreenResponse>> getScreensByType(
            @PathVariable Long theaterId,
            @PathVariable ScreenType screenType
    ) {

        return ResponseEntity.ok(
                screenService.getScreensByTheaterAndType(
                        theaterId,
                        screenType
                )
        );
    }

   
    // FILTER BY AUDIO TYPE
   

    @GetMapping("/theater/{theaterId}/audio/{audioType}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<ScreenResponse>> getScreensByAudioType(
            @PathVariable Long theaterId,
            @PathVariable AudioType audioType
    ) {

        return ResponseEntity.ok(
                screenService.getScreensByTheaterAndAudioType(
                        theaterId,
                        audioType
                )
        );
    }

   
    // FILTER BY SCREEN TYPE + AUDIO TYPE
   

    @GetMapping("/theater/{theaterId}/filter")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<ScreenResponse>> getScreensByFilters(
            @PathVariable Long theaterId,
            @RequestParam ScreenType screenType,
            @RequestParam AudioType audioType,
            @RequestParam(required = false) ScreenStatus status
    ) {

        if (status == null) {

            return ResponseEntity.ok(
                    screenService.getScreensByTheaterAndTypeAndAudio(
                            theaterId,
                            screenType,
                            audioType
                    )
            );
        }

        return ResponseEntity.ok(
                screenService.getScreensByTheaterFilters(
                        theaterId,
                        screenType,
                        audioType,
                        status
                )
        );
    }

   
    // GET SCREENS BY STATUS
   

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<ScreenResponse>> getScreensByStatus(
            @PathVariable ScreenStatus status
    ) {

        return ResponseEntity.ok(
                screenService.getScreensByStatus(status)
        );
    }

   
    // UPDATE SCREEN
   

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ScreenResponse> updateScreen(
            @PathVariable Long id,
            @Valid @RequestBody UpdateScreenRequest request
    ) {

        ScreenResponse response =
                screenService.updateScreen(
                        id,
                        request
                );

        return ResponseEntity.ok(response);
    }

   
    // ACTIVATE SCREEN
   

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> activateScreen(
            @PathVariable Long id
    ) {

        screenService.activateScreen(id);

        return ResponseEntity
                .noContent()
                .build();
    }

   
    // DEACTIVATE SCREEN
   

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> deactivateScreen(
            @PathVariable Long id
    ) {

        screenService.deactivateScreen(id);

        return ResponseEntity
                .noContent()
                .build();
    }

    // get theaters by its filters
    @GetMapping("/theaters")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CUSTOMER')")
    public ResponseEntity<List<Long>> findTheaterIdsByFilters(

            @RequestParam(required = false)
            ScreenType screenType,

            @RequestParam(required = false)
            AudioType audioType,

            @RequestParam(required = false)
            ScreenStatus status
    ) {

        List<Long> theaterIds =
                screenService.findTheaterIdsByFilters(
                        screenType,
                        audioType,
                        status
                );

        return ResponseEntity.ok(theaterIds);
    }


}
