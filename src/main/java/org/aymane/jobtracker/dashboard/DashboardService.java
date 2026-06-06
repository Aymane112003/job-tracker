package org.aymane.jobtracker.dashboard;

import org.aymane.jobtracker.dashboard.dto.ApplicationStatusCountResponse;
import org.aymane.jobtracker.dashboard.dto.DashboardSummaryResponse;
import org.aymane.jobtracker.followup.FollowUp;
import org.aymane.jobtracker.followup.FollowUpRepository;
import org.aymane.jobtracker.followup.dto.FollowUpResponse;
import org.aymane.jobtracker.interview.Interview;
import org.aymane.jobtracker.interview.InterviewRepository;
import org.aymane.jobtracker.interview.dto.InterviewResponse;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;
import org.aymane.jobtracker.jobapplication.JobApplication;
import org.aymane.jobtracker.jobapplication.JobApplicationRepository;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationResponse;
import org.aymane.jobtracker.joboffer.JobOffer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final JobApplicationRepository jobApplicationRepository;
    private final InterviewRepository interviewRepository;
    private final FollowUpRepository followUpRepository;

    public DashboardService(
            JobApplicationRepository jobApplicationRepository,
            InterviewRepository interviewRepository,
            FollowUpRepository followUpRepository
    ) {
        this.jobApplicationRepository = jobApplicationRepository;
        this.interviewRepository = interviewRepository;
        this.followUpRepository = followUpRepository;
    }

    public DashboardSummaryResponse getSummary() {
        List<ApplicationStatus> inProgressStatuses = getInProgressStatuses();

        long totalApplications = jobApplicationRepository.count();
        long applicationsInProgress = jobApplicationRepository.countByStatusIn(inProgressStatuses);
        long acceptedApplications = jobApplicationRepository.countByStatus(ApplicationStatus.ACCEPTEE);
        long rejectedApplications = jobApplicationRepository.countByStatus(ApplicationStatus.REFUSEE);
        long todoFollowUps = followUpRepository.findByDoneFalseAndPlannedDateLessThanEqual(LocalDate.now()).size();
        long upcomingInterviews = getUpcomingInterviewsInternal().size();

        return new DashboardSummaryResponse(
                totalApplications,
                applicationsInProgress,
                acceptedApplications,
                rejectedApplications,
                todoFollowUps,
                upcomingInterviews
        );
    }

    public List<ApplicationStatusCountResponse> getApplicationsByStatus() {
        return Arrays.stream(ApplicationStatus.values())
                .map(status -> new ApplicationStatusCountResponse(
                        status,
                        jobApplicationRepository.countByStatus(status)
                ))
                .toList();
    }

    public List<JobApplicationResponse> getApplicationsInProgress() {
        return jobApplicationRepository.findByStatusIn(getInProgressStatuses())
                .stream()
                .map(this::mapApplicationToResponse)
                .toList();
    }

    public List<InterviewResponse> getUpcomingInterviews() {
        return getUpcomingInterviewsInternal()
                .stream()
                .map(this::mapInterviewToResponse)
                .toList();
    }

    public List<FollowUpResponse> getTodoFollowUps() {
        return followUpRepository.findByDoneFalseAndPlannedDateLessThanEqual(LocalDate.now())
                .stream()
                .map(this::mapFollowUpToResponse)
                .toList();
    }

    private List<Interview> getUpcomingInterviewsInternal() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().plusDays(7).atTime(23, 59, 59);

        return interviewRepository.findByInterviewDateTimeBetweenOrderByInterviewDateTimeAsc(start, end);
    }

    private List<ApplicationStatus> getInProgressStatuses() {
        return List.of(
                ApplicationStatus.ENVOYEE,
                ApplicationStatus.ENTRETIEN_RH,
                ApplicationStatus.ENTRETIEN_TECH
        );
    }

    private JobApplicationResponse mapApplicationToResponse(JobApplication application) {
        JobOffer jobOffer = application.getJobOffer();

        return new JobApplicationResponse(
                application.getId(),
                application.getApplicationDate(),
                application.getStatus(),
                application.getNotes(),
                jobOffer.getId(),
                jobOffer.getTitle(),
                jobOffer.getCompany().getId(),
                jobOffer.getCompany().getName()
        );
    }

    private InterviewResponse mapInterviewToResponse(Interview interview) {
        JobApplication application = interview.getJobApplication();
        JobOffer jobOffer = application.getJobOffer();

        return new InterviewResponse(
                interview.getId(),
                interview.getInterviewDateTime(),
                interview.getType(),
                interview.getNotes(),
                application.getId(),
                application.getStatus(),
                jobOffer.getId(),
                jobOffer.getTitle(),
                jobOffer.getCompany().getId(),
                jobOffer.getCompany().getName()
        );
    }

    private FollowUpResponse mapFollowUpToResponse(FollowUp followUp) {
        JobApplication application = followUp.getJobApplication();
        JobOffer jobOffer = application.getJobOffer();

        return new FollowUpResponse(
                followUp.getId(),
                followUp.getPlannedDate(),
                followUp.isDone(),
                followUp.getDoneDate(),
                followUp.getNotes(),
                application.getId(),
                application.getStatus(),
                jobOffer.getId(),
                jobOffer.getTitle(),
                jobOffer.getCompany().getId(),
                jobOffer.getCompany().getName()
        );
    }
}