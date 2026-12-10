package com.example.MovieBooking.user.controller;

import com.example.MovieBooking.user.dto.request.CreateManagerRequest;
import com.example.MovieBooking.user.dto.response.ManagerResponse;
import com.example.MovieBooking.user.service.ManagerService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/managers")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
public class ManagerController {

    private final ManagerService managerService;

    @PostMapping
    public ResponseEntity<ManagerResponse> createManager(
            @Valid @RequestBody CreateManagerRequest request
    ) {

        ManagerResponse response =
                managerService.createManager(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}