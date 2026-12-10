package com.example.MovieBooking.admin;

import com.example.MovieBooking.user.dto.response.UserResponse;
import com.example.MovieBooking.user.enums.Role;
import com.example.MovieBooking.user.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "Bearer Authentication")
public class AdminUserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        return ResponseEntity.ok(
                userService.getAllUsers()
        );
    }

    @GetMapping("/customers")
    public ResponseEntity<List<UserResponse>> getCustomers() {

        return ResponseEntity.ok(
                userService.getCustomers()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserResponse>> searchUsers(
            @RequestParam Role role,
            @RequestParam(required = false) String keyword
    ) {

        return ResponseEntity.ok(
                userService.searchUsers(role, keyword)
        );
    }
    @GetMapping("/managers")
    public ResponseEntity<List<UserResponse>> getManagers() {

        return ResponseEntity.ok(
                userService.getManagers()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                userService.getUserById(id)
        );
    }

    @PatchMapping("/{id}/enable")
    public ResponseEntity<Void> enableUser(
            @PathVariable Long id
    ) {

        userService.enableUser(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/disable")
    public ResponseEntity<Void> disableUser(
            @PathVariable Long id, Authentication authentication
            ) {

        userService.disableUser(id, authentication.getName());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/enabled")
    public ResponseEntity<List<UserResponse>> getEnabledUsers() {

        return ResponseEntity.ok(
                userService.getEnabledUsers()
        );
    }
    @GetMapping("/disabled")
    public ResponseEntity<List<UserResponse>> getDisabledUsers() {

        return ResponseEntity.ok(
                userService.getDisabledUsers()
        );
    }
}

