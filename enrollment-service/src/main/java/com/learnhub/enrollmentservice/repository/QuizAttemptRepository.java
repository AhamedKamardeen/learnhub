package com.learnhub.enrollmentservice.repository;

import com.learnhub.enrollmentservice.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByEnrollmentIdOrderByAttemptedAtDesc(Long enrollmentId);
}
