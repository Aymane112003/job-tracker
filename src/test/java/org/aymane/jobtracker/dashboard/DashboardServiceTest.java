package org.aymane.jobtracker.dashboard;

import org.aymane.jobtracker.company.Company;
import org.aymane.jobtracker.dashboard.dto.ApplicationStatusCountResponse;
import org.aymane.jobtracker.dashboard.dto.DashboardSummaryResponse;
import org.aymane.jobtracker.followup.FollowUp;
import org.aymane.jobtracker.followup.FollowUpRepository;
import org.aymane.jobtracker.followup.dto.FollowUpResponse;
import org.aymane.jobtracker.interview.Interview;
import org.aymane.jobtracker.interview.InterviewRepository;
import org.aymane.jobtracker.interview.InterviewType;
import org.aymane.jobtracker.interview.dto.InterviewResponse;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;
import org.aymane.jobtracker.jobapplication.JobApplication;
import org.aymane.jobtracker.jobapplication.JobApplicationRepository;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationResponse;
import org.aymane.jobtracker.joboffer.JobOffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private JobApplicationRepository jobApplicationRepository;

    @Mock
    private InterviewRepository interviewRepository;

    @Mock
    private FollowUpRepository followUpRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void getSummary_shouldReturnDashboardSummary() {
        FollowUp followUp = createFollowUp(false);
        Interview interview = createInterview();

        when(jobApplicationRepository.count()).thenReturn(10L);
        when(jobApplicationRepository.countByStatusIn(List.of(
                ApplicationStatus.ENVOYEE,
                ApplicationStatus.ENTRETIEN_RH,
                ApplicationStatus.ENTRETIEN_TECH
        ))).thenReturn(6L);
        when(jobApplicationRepository.countByStatus(ApplicationStatus.ACCEPTEE)).thenReturn(2L);
        when(jobApplicationRepository.countByStatus(ApplicationStatus.REFUSEE)).thenReturn(2L);
        when(followUpRepository.findByDoneFalseAndPlannedDateLessThanEqual(LocalDate.now()))
                .thenReturn(List.of(followUp));
        when(interviewRepository.findByInterviewDateTimeBetweenOrderByInterviewDateTimeAsc(
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(interview));

        DashboardSummaryResponse result = dashboardService.getSummary();

        assertThat(result.getTotalApplications()).isEqualTo(10L);
        assertThat(result.getApplicationsInProgress()).isEqualTo(6L);
        assertThat(result.getAcceptedApplications()).isEqualTo(2L);
        assertThat(result.getRejectedApplications()).isEqualTo(2L);
        assertThat(result.getTodoFollowUps()).isEqualTo(1L);
        assertThat(result.getUpcomingInterviews()).isEqualTo(1L);

        verify(jobApplicationRepository).count();
        verify(jobApplicationRepository).countByStatus(ApplicationStatus.ACCEPTEE);
        verify(jobApplicationRepository).countByStatus(ApplicationStatus.REFUSEE);
        verify(followUpRepository).findByDoneFalseAndPlannedDateLessThanEqual(LocalDate.now());
        verify(interviewRepository).findByInterviewDateTimeBetweenOrderByInterviewDateTimeAsc(
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );
    }

    @Test
    void getApplicationsByStatus_shouldReturnCountForEachStatus() {
        when(jobApplicationRepository.countByStatus(ApplicationStatus.ENVOYEE)).thenReturn(3L);
        when(jobApplicationRepository.countByStatus(ApplicationStatus.ENTRETIEN_RH)).thenReturn(2L);
        when(jobApplicationRepository.countByStatus(ApplicationStatus.ENTRETIEN_TECH)).thenReturn(1L);
        when(jobApplicationRepository.countByStatus(ApplicationStatus.REFUSEE)).thenReturn(4L);
        when(jobApplicationRepository.countByStatus(ApplicationStatus.ACCEPTEE)).thenReturn(1L);

        List<ApplicationStatusCountResponse> result = dashboardService.getApplicationsByStatus();

        assertThat(result).hasSize(5);
        assertThat(result.get(0).getStatus()).isEqualTo(ApplicationStatus.ENVOYEE);
        assertThat(result.get(0).getCount()).isEqualTo(3L);
        assertThat(result.get(1).getStatus()).isEqualTo(ApplicationStatus.ENTRETIEN_RH);
        assertThat(result.get(1).getCount()).isEqualTo(2L);
        assertThat(result.get(2).getStatus()).isEqualTo(ApplicationStatus.ENTRETIEN_TECH);
        assertThat(result.get(2).getCount()).isEqualTo(1L);
        assertThat(result.get(3).getStatus()).isEqualTo(ApplicationStatus.REFUSEE);
        assertThat(result.get(3).getCount()).isEqualTo(4L);
        assertThat(result.get(4).getStatus()).isEqualTo(ApplicationStatus.ACCEPTEE);
        assertThat(result.get(4).getCount()).isEqualTo(1L);

        verify(jobApplicationRepository, times(5)).countByStatus(any(ApplicationStatus.class));
    }

    @Test
    void getApplicationsInProgress_shouldReturnOnlyInProgressApplications() {
        JobApplication application = createJobApplication(ApplicationStatus.ENTRETIEN_RH);

        when(jobApplicationRepository.findByStatusIn(List.of(
                ApplicationStatus.ENVOYEE,
                ApplicationStatus.ENTRETIEN_RH,
                ApplicationStatus.ENTRETIEN_TECH
        ))).thenReturn(List.of(application));

        List<JobApplicationResponse> result = dashboardService.getApplicationsInProgress();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(ApplicationStatus.ENTRETIEN_RH);
        assertThat(result.get(0).getJobOfferTitle()).isEqualTo("Java Backend Developer");
        assertThat(result.get(0).getCompanyName()).isEqualTo("Capgemini");

        verify(jobApplicationRepository).findByStatusIn(List.of(
                ApplicationStatus.ENVOYEE,
                ApplicationStatus.ENTRETIEN_RH,
                ApplicationStatus.ENTRETIEN_TECH
        ));
    }

    @Test
    void getUpcomingInterviews_shouldReturnInterviewsInNextSevenDays() {
        Interview interview = createInterview();

        when(interviewRepository.findByInterviewDateTimeBetweenOrderByInterviewDateTimeAsc(
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(interview));

        List<InterviewResponse> result = dashboardService.getUpcomingInterviews();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getType()).isEqualTo(InterviewType.RH);
        assertThat(result.get(0).getJobOfferTitle()).isEqualTo("Java Backend Developer");
        assertThat(result.get(0).getCompanyName()).isEqualTo("Capgemini");

        verify(interviewRepository).findByInterviewDateTimeBetweenOrderByInterviewDateTimeAsc(
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );
    }

    @Test
    void getTodoFollowUps_shouldReturnTodoFollowUps() {
        FollowUp followUp = createFollowUp(false);

        when(followUpRepository.findByDoneFalseAndPlannedDateLessThanEqual(LocalDate.now()))
                .thenReturn(List.of(followUp));

        List<FollowUpResponse> result = dashboardService.getTodoFollowUps();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).isDone()).isFalse();
        assertThat(result.get(0).getNotes()).isEqualTo("Follow recruiter by email");
        assertThat(result.get(0).getCompanyName()).isEqualTo("Capgemini");

        verify(followUpRepository).findByDoneFalseAndPlannedDateLessThanEqual(LocalDate.now());
    }

    private Company createCompany() {
        return new Company(1L, "Capgemini", "Casablanca", "https://www.capgemini.com");
    }

    private JobOffer createJobOffer() {
        return new JobOffer(
                1L,
                "Java Backend Developer",
                "Build REST APIs",
                "Java, Spring Boot",
                BigDecimal.valueOf(45000),
                createCompany()
        );
    }

    private JobApplication createJobApplication(ApplicationStatus status) {
        return new JobApplication(
                1L,
                LocalDate.of(2026, 6, 1),
                status,
                "Application notes",
                createJobOffer()
        );
    }

    private Interview createInterview() {
        return new Interview(
                1L,
                LocalDateTime.now().plusDays(2),
                InterviewType.RH,
                "Interview notes",
                createJobApplication(ApplicationStatus.ENTRETIEN_RH)
        );
    }

    private FollowUp createFollowUp(boolean done) {
        return new FollowUp(
                1L,
                LocalDate.now(),
                done,
                done ? LocalDate.now() : null,
                "Follow recruiter by email",
                createJobApplication(ApplicationStatus.ENVOYEE)
        );
    }
}