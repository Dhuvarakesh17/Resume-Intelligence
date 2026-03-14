package com.dk.resumeai.resumebackend.repository;

import com.dk.resumeai.resumebackend.model.entity.ResumeScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ResumeScoreRepository extends JpaRepository<ResumeScore, Long> {

    Optional<ResumeScore> findByResumeId(Long resumeId);

    @Query("SELECT MAX(s.overallScore) FROM ResumeScore s WHERE s.resume.user.id = :userId")
    Optional<Integer> findBestScoreByUserId(@Param("userId") Long userId);

    @Query("SELECT AVG(s.overallScore) FROM ResumeScore s WHERE s.resume.user.id = :userId")
    Optional<Double> findAverageScoreByUserId(@Param("userId") Long userId);
}
