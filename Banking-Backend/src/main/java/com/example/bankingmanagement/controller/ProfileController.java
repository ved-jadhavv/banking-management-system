package com.example.bankingmanagement.controller;

import com.example.bankingmanagement.dto.request.ChangePasswordRequest;
import com.example.bankingmanagement.dto.request.UpdateProfileRequest;
import com.example.bankingmanagement.dto.response.UserResponse;
import com.example.bankingmanagement.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService profileService;
    public ProfileController(ProfileService profileService) { this.profileService = profileService; }

    @GetMapping
    public UserResponse getProfile(@AuthenticationPrincipal UserDetails principal) {
        return profileService.getProfile(principal.getUsername());
    }

    @PutMapping
    public UserResponse updateProfile(@AuthenticationPrincipal UserDetails principal,
                                      @Valid @RequestBody UpdateProfileRequest request) {
        return profileService.updateProfile(principal.getUsername(), request);
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal UserDetails principal,
                                                 @Valid @RequestBody ChangePasswordRequest request) {
        profileService.changePassword(principal.getUsername(), request);
        return ResponseEntity.noContent().build();
    }
}
