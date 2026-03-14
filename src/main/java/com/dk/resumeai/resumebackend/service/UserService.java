package com.dk.resumeai.resumebackend.service;

import com.dk.resumeai.resumebackend.model.dto.RegisterRequest;
import com.dk.resumeai.resumebackend.model.dto.UserProfileResponse;
import com.dk.resumeai.resumebackend.model.dto.UserUpdateRequest;
import com.dk.resumeai.resumebackend.model.entity.User;
import com.dk.resumeai.resumebackend.repository.ResumeRepository;
import com.dk.resumeai.resumebackend.repository.ResumeScoreRepository;
import com.dk.resumeai.resumebackend.repository.UserRepository;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ResumeRepository resumeRepository;
    private final ResumeScoreRepository resumeScoreRepository;
    private final BlobStorageService blobStorageService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       ResumeRepository resumeRepository,
                       ResumeScoreRepository resumeScoreRepository,
                       BlobStorageService blobStorageService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.resumeRepository = resumeRepository;
        this.resumeScoreRepository = resumeScoreRepository;
        this.blobStorageService = blobStorageService;
    }

    public User getCurrentUser() {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public void register(RegisterRequest request) {
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setRole("USER");
        userRepository.save(user);
    }

    /** Returns current user's profile enriched with dashboard stats. */
    public UserProfileResponse getMyProfile() {
        User user = getCurrentUser();
        UserProfileResponse profile = UserProfileResponse.fromEntity(user);

        long totalResumes = resumeRepository.countByUserId(user.getId());
        profile.setTotalResumes((int) totalResumes);
        profile.setBestScore(resumeScoreRepository.findBestScoreByUserId(user.getId()).orElse(null));
        profile.setAverageScore(resumeScoreRepository.findAverageScoreByUserId(user.getId())
                .map(avg -> Math.round(avg * 10.0) / 10.0)
                .orElse(null));
        profile.setLastUploadedAt(resumeRepository.findLastUploadedAtByUserId(user.getId()).orElse(null));

        return profile;
    }

    /** Updates mutable profile fields — null values are ignored (partial update). */
    public UserProfileResponse updateMyProfile(UserUpdateRequest request) {
        User user = getCurrentUser();

        if (request.getName() != null)       user.setName(request.getName());
        if (request.getPhone() != null)      user.setPhone(request.getPhone());
        if (request.getLocation() != null)   user.setLocation(request.getLocation());
        if (request.getBio() != null)        user.setBio(request.getBio());
        if (request.getAvatarUrl() != null)  user.setAvatarUrl(request.getAvatarUrl());
        if (request.getLinkedinUrl() != null) user.setLinkedinUrl(request.getLinkedinUrl());
        if (request.getGithubUrl() != null)  user.setGithubUrl(request.getGithubUrl());
        if (request.getWebsiteUrl() != null) user.setWebsiteUrl(request.getWebsiteUrl());

        userRepository.save(user);
        return getMyProfile();
    }

    /**
     * Uploads an avatar image to Azure Blob Storage, saves the SAS URL
     * on the user record, and returns the updated profile.
     */
    public UserProfileResponse uploadAvatar(MultipartFile file) throws IOException {
        User user = getCurrentUser();
        String avatarUrl = blobStorageService.uploadAvatar(file, user.getId());
        user.setAvatarUrl(avatarUrl);
        userRepository.save(user);
        return getMyProfile();
    }
}
