package org.aymane.jobtracker.interview;

import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.company.Company;
import org.aymane.jobtracker.interview.dto.InterviewRequest;
import org.aymane.jobtracker.interview.dto.InterviewResponse;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;
import org.aymane.jobtracker.jobapplication.JobApplication;
import org.aymane.jobtracker.jobapplication.JobApplicationRepository;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InterviewServiceTest {

    @Mock
    private InterviewRepository interviewRepository;

    @Mock
    private JobApplicationRepository jobApplicationRepository;

    @InjectMocks
    private InterviewService interviewService;

    @Test
    void getInterviews_shouldReturnAllInterviews() {
        JobApplication application = createJobApplication();

        Interview interview1 = new Interview(
                1L,
                LocalDateTime.of(2026, 6, 10, 10, 30),
                InterviewType.RH,
                "HR interview notes",
                application
        );

        Interview interview2 = new Interview(
                2L,
                LocalDateTime.of(2026, 6, 12, 14, 0),
                InterviewType.TECHNIQUE,
                "Technical interview notes",
                application
        );

        when(interviewRepository.findAll()).thenReturn(List.of(interview1, interview2));

        List<InterviewResponse> result = interviewService.getInterviews();

        assertThat(result).hasSize(2);

        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(0).getType()).isEqualTo(InterviewType.RH);
        assertThat(result.get(0).getJobApplicationId()).isEqualTo(1L);
        assertThat(result.get(0).getApplicationStatus()).isEqualTo(ApplicationStatus.ENTRETIEN_RH);
        assertThat(result.get(0).getJobOfferId()).isEqualTo(1L);
        assertThat(result.get(0).getJobOfferTitle()).isEqualTo("Java Backend Developer");
        assertThat(result.get(0).getCompanyId()).isEqualTo(1L);
        assertThat(result.get(0).getCompanyName()).isEqualTo("Capgemini");

        verify(interviewRepository).findAll();
    }

    @Test
    void getInterview_whenInterviewExists_shouldReturnInterview() {
        JobApplication application = createJobApplication();

        Interview interview = new Interview(
                1L,
                LocalDateTime.of(2026, 6, 10, 10, 30),
                InterviewType.RH,
                "HR interview notes",
                application
        );

        when(interviewRepository.findById(1L)).thenReturn(Optional.of(interview));

        InterviewResponse result = interviewService.getInterview(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getInterviewDateTime()).isEqualTo(LocalDateTime.of(2026, 6, 10, 10, 30));
        assertThat(result.getType()).isEqualTo(InterviewType.RH);
        assertThat(result.getNotes()).isEqualTo("HR interview notes");
        assertThat(result.getJobApplicationId()).isEqualTo(1L);
        assertThat(result.getCompanyName()).isEqualTo("Capgemini");

        verify(interviewRepository).findById(1L);
    }

    @Test
    void getInterview_whenInterviewDoesNotExist_shouldThrowResourceNotFoundException() {
        when(interviewRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> interviewService.getInterview(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Interview not found with id: 99");

        verify(interviewRepository).findById(99L);
    }

    @Test
    void getInterviewsByApplication_whenApplicationExists_shouldReturnInterviews() {
        JobApplication application = createJobApplication();

        Interview interview = new Interview(
                1L,
                LocalDateTime.of(2026, 6, 10, 10, 30),
                InterviewType.RH,
                "HR interview notes",
                application
        );

        when(jobApplicationRepository.existsById(1L)).thenReturn(true);
        when(interviewRepository.findByJobApplicationId(1L)).thenReturn(List.of(interview));

        List<InterviewResponse> result = interviewService.getInterviewsByApplication(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getJobApplicationId()).isEqualTo(1L);
        assertThat(result.get(0).getType()).isEqualTo(InterviewType.RH);

        verify(jobApplicationRepository).existsById(1L);
        verify(interviewRepository).findByJobApplicationId(1L);
    }

    @Test
    void getInterviewsByApplication_whenApplicationDoesNotExist_shouldThrowResourceNotFoundException() {
        when(jobApplicationRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> interviewService.getInterviewsByApplication(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Job application not found with id: 99");

        verify(jobApplicationRepository).existsById(99L);
        verify(interviewRepository, never()).findByJobApplicationId(99L);
    }

    @Test
    void createInterview_whenApplicationExists_shouldCreateInterview() {
        JobApplication application = createJobApplication();

        InterviewRequest request = new InterviewRequest();
        request.setInterviewDateTime(LocalDateTime.of(2026, 6, 10, 10, 30));
        request.setType(InterviewType.RH);
        request.setNotes("HR interview notes");
        request.setJobApplicationId(1L);

        Interview savedInterview = new Interview(
                1L,
                LocalDateTime.of(2026, 6, 10, 10, 30),
                InterviewType.RH,
                "HR interview notes",
                application
        );

        when(jobApplicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(interviewRepository.save(any(Interview.class))).thenReturn(savedInterview);

        InterviewResponse result = interviewService.createInterview(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getInterviewDateTime()).isEqualTo(LocalDateTime.of(2026, 6, 10, 10, 30));
        assertThat(result.getType()).isEqualTo(InterviewType.RH);
        assertThat(result.getNotes()).isEqualTo("HR interview notes");
        assertThat(result.getJobApplicationId()).isEqualTo(1L);
        assertThat(result.getCompanyName()).isEqualTo("Capgemini");

        verify(jobApplicationRepository).findById(1L);
        verify(interviewRepository).save(any(Interview.class));
    }

    @Test
    void createInterview_whenApplicationDoesNotExist_shouldThrowResourceNotFoundException() {
        InterviewRequest request = new InterviewRequest();
        request.setInterviewDateTime(LocalDateTime.of(2026, 6, 10, 10, 30));
        request.setType(InterviewType.RH);
        request.setNotes("HR interview notes");
        request.setJobApplicationId(99L);

        when(jobApplicationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> interviewService.createInterview(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Job application not found with id: 99");

        verify(jobApplicationRepository).findById(99L);
        verify(interviewRepository, never()).save(any(Interview.class));
    }

    @Test
    void updateInterview_whenInterviewAndApplicationExist_shouldUpdateInterview() {
        JobApplication application = createJobApplication();

        Interview existingInterview = new Interview(
                1L,
                LocalDateTime.of(2026, 6, 10, 10, 30),
                InterviewType.RH,
                "Old notes",
                application
        );

        InterviewRequest request = new InterviewRequest();
        request.setInterviewDateTime(LocalDateTime.of(2026, 6, 12, 14, 0));
        request.setType(InterviewType.TECHNIQUE);
        request.setNotes("Technical interview notes");
        request.setJobApplicationId(1L);

        Interview updatedInterview = new Interview(
                1L,
                LocalDateTime.of(2026, 6, 12, 14, 0),
                InterviewType.TECHNIQUE,
                "Technical interview notes",
                application
        );

        when(interviewRepository.findById(1L)).thenReturn(Optional.of(existingInterview));
        when(jobApplicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(interviewRepository.save(existingInterview)).thenReturn(updatedInterview);

        InterviewResponse result = interviewService.updateInterview(1L, request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getInterviewDateTime()).isEqualTo(LocalDateTime.of(2026, 6, 12, 14, 0));
        assertThat(result.getType()).isEqualTo(InterviewType.TECHNIQUE);
        assertThat(result.getNotes()).isEqualTo("Technical interview notes");

        verify(interviewRepository).findById(1L);
        verify(jobApplicationRepository).findById(1L);
        verify(interviewRepository).save(existingInterview);
    }

    @Test
    void updateInterview_whenInterviewDoesNotExist_shouldThrowResourceNotFoundException() {
        InterviewRequest request = new InterviewRequest();
        request.setInterviewDateTime(LocalDateTime.of(2026, 6, 12, 14, 0));
        request.setType(InterviewType.TECHNIQUE);
        request.setJobApplicationId(1L);

        when(interviewRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> interviewService.updateInterview(99L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Interview not found with id: 99");

        verify(interviewRepository).findById(99L);
        verify(jobApplicationRepository, never()).findById(anyLong());
        verify(interviewRepository, never()).save(any(Interview.class));
    }

    @Test
    void deleteInterview_whenInterviewExists_shouldDeleteInterview() {
        when(interviewRepository.existsById(1L)).thenReturn(true);

        interviewService.deleteInterview(1L);

        verify(interviewRepository).existsById(1L);
        verify(interviewRepository).deleteById(1L);
    }

    @Test
    void deleteInterview_whenInterviewDoesNotExist_shouldThrowResourceNotFoundException() {
        when(interviewRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> interviewService.deleteInterview(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Interview not found with id: 99");

        verify(interviewRepository).existsById(99L);
        verify(interviewRepository, never()).deleteById(99L);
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

    private JobApplication createJobApplication() {
        return new JobApplication(
                1L,
                LocalDate.of(2026, 6, 1),
                ApplicationStatus.ENTRETIEN_RH,
                "Application notes",
                createJobOffer()
        );
    }
}