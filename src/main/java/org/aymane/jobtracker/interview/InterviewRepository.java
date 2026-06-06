package org.aymane.jobtracker.interview;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    List<Interview> findByJobApplicationId(Long jobApplicationId);

    List<Interview> findByInterviewDateTimeBetweenOrderByInterviewDateTimeAsc(
            LocalDateTime start,
            LocalDateTime end
    );
}