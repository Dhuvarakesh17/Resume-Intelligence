package com.dk.resumeai.resumebackend.repository;

import com.dk.resumeai.resumebackend.model.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    Optional<Resume> findByIdAndUserId(Long resumeId, Long userId);

    List<Resume> findAllByUserId(Long userId);

    long countByUserId(Long userId);

    @Query("SELECT MAX(r.uploadedAt) FROM Resume r WHERE r.user.id = :userId")
    Optional<LocalDateTime> findLastUploadedAtByUserId(@Param("userId") Long userId);
}
