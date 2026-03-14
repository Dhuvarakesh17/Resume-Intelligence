package com.dk.resumeai.resumebackend.controller;

import com.dk.resumeai.resumebackend.model.dto.UserProfileResponse;
import com.dk.resumeai.resumebackend.model.dto.UserUpdateRequest;
import com.dk.resumeai.resumebackend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * User profile and dashboard endpoints.
 * All routes require JWT authentication.
 *
 * GET  /api/users/me  — fetch profile + dashboard stats
 * PATCH /api/users/me — update profile fields (partial)
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Returns the authenticated user's full profile and dashboard statistics.
     *
     * Dashboard stats included:
     *  - totalResumes   — number of resumes uploaded
     *  - bestScore      — highest overall score across all resumes (null if none scored)
     *  - averageScore   — average overall score (null if none scored)
     *  - lastUploadedAt — timestamp of most recent upload (null if no resumes)
     */
    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile() {
        return ResponseEntity.ok(userService.getMyProfile());
    }

    /**
     * Partially updates the authenticated user's profile.
     * Only non-null fields in the request body are applied.
     * Returns the updated profile with latest dashboard stats.
     */
    @PatchMapping("/me")
    public ResponseEntity<UserProfileResponse> updateMyProfile(
            @Valid @RequestBody UserUpdateRequest request
    ) {
        return ResponseEntity.ok(userService.updateMyProfile(request));
    }

    /**
     * Uploads a profile avatar image (JPEG, PNG, WEBP, GIF — max 5 MB).
     * Stores the file in Azure Blob Storage and saves the SAS URL on the user record.
     * Returns the updated profile.
     */
    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserProfileResponse> uploadAvatar(
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        return ResponseEntity.ok(userService.uploadAvatar(file));
    }
}
