package org.aymane.jobtracker.jobapplication;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByStatus(ApplicationStatus status);

    List<JobApplication> findByStatusIn(List<ApplicationStatus> statuses);

    List<JobApplication> findByJobOfferId(Long jobOfferId);

    long countByStatus(ApplicationStatus status);

    long countByStatusIn(List<ApplicationStatus> statuses);
}