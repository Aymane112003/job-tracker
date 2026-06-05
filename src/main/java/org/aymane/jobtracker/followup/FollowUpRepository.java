package org.aymane.jobtracker.followup;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FollowUpRepository extends JpaRepository<FollowUp, Long> {

    List<FollowUp> findByJobApplicationId(Long jobApplicationId);

    List<FollowUp> findByDoneFalseAndPlannedDateLessThanEqual(LocalDate date);
}