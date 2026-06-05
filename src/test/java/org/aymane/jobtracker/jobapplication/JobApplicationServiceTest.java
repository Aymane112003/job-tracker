package org.aymane.jobtracker.jobapplication;

import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.company.Company;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationRequest;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationResponse;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationStatusUpdateRequest;
import org.aymane.jobtracker.joboffer.JobOffer;
import org.aymane.jobtracker.joboffer.JobOfferRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    private JobApplicationRepository jobApplicationRepository;

    @Mock
    private JobOfferRepository jobOfferRepository;

    @InjectMocks
    private JobApplicationService jobApplicationService;

    @Test
    void getApplications_shouldReturnAllApplications() {
        Company company = createCompany();
        JobOffer jobOffer = createJobOffer(company);

        JobApplication application1 = new JobApplication(
                1L,
                LocalDate.of(2026, 6, 1),
                ApplicationStatus.ENVOYEE,
                "Applied on company website",
                jobOffer
        );

        JobApplication application2 = new JobApplication(
                2L,
                LocalDate.of(2026, 6, 2),
                ApplicationStatus.ENTRETIEN_RH,
                "HR interview planned",
                jobOffer
        );

        when(jobApplicationRepository.findAll()).thenReturn(List.of(application1, application2));

        List<JobApplicationResponse> result = jobApplicationService.getApplications();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(0).getStatus()).isEqualTo(ApplicationStatus.ENVOYEE);
        assertThat(result.get(0).getJobOfferId()).isEqualTo(1L);
        assertThat(result.get(0).getJobOfferTitle()).isEqualTo("Java Backend Developer");
        assertThat(result.get(0).getCompanyId()).isEqualTo(1L);
        assertThat(result.get(0).getCompanyName()).isEqualTo("Capgemini");

        verify(jobApplicationRepository).findAll();
    }

    @Test
    void getApplication_whenApplicationExists_shouldReturnApplication() {
        Company company = createCompany();
        JobOffer jobOffer = createJobOffer(company);

        JobApplication application = new JobApplication(
                1L,
                LocalDate.of(2026, 6, 1),
                ApplicationStatus.ENVOYEE,
                "Applied on company website",
                jobOffer
        );

        when(jobApplicationRepository.findById(1L)).thenReturn(Optional.of(application));

        JobApplicationResponse result = jobApplicationService.getApplication(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getApplicationDate()).isEqualTo(LocalDate.of(2026, 6, 1));
        assertThat(result.getStatus()).isEqualTo(ApplicationStatus.ENVOYEE);
        assertThat(result.getNotes()).isEqualTo("Applied on company website");
        assertThat(result.getJobOfferId()).isEqualTo(1L);
        assertThat(result.getCompanyName()).isEqualTo("Capgemini");

        verify(jobApplicationRepository).findById(1L);
    }

    @Test
    void getApplication_whenApplicationDoesNotExist_shouldThrowResourceNotFoundException() {
        when(jobApplicationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jobApplicationService.getApplication(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Job application not found with id: 99");

        verify(jobApplicationRepository).findById(99L);
    }

    @Test
    void getApplicationsByStatus_shouldReturnApplicationsWithGivenStatus() {
        Company company = createCompany();
        JobOffer jobOffer = createJobOffer(company);

        JobApplication application = new JobApplication(
                1L,
                LocalDate.of(2026, 6, 1),
                ApplicationStatus.ENTRETIEN_RH,
                "HR interview planned",
                jobOffer
        );

        when(jobApplicationRepository.findByStatus(ApplicationStatus.ENTRETIEN_RH))
                .thenReturn(List.of(application));

        List<JobApplicationResponse> result = jobApplicationService.getApplicationsByStatus(ApplicationStatus.ENTRETIEN_RH);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(ApplicationStatus.ENTRETIEN_RH);

        verify(jobApplicationRepository).findByStatus(ApplicationStatus.ENTRETIEN_RH);
    }

    @Test
    void createApplication_whenJobOfferExists_shouldCreateApplication() {
        Company company = createCompany();
        JobOffer jobOffer = createJobOffer(company);

        JobApplicationRequest request = new JobApplicationRequest();
        request.setApplicationDate(LocalDate.of(2026, 6, 1));
        request.setStatus(ApplicationStatus.ENVOYEE);
        request.setNotes("Applied on company website");
        request.setJobOfferId(1L);

        JobApplication savedApplication = new JobApplication(
                1L,
                LocalDate.of(2026, 6, 1),
                ApplicationStatus.ENVOYEE,
                "Applied on company website",
                jobOffer
        );

        when(jobOfferRepository.findById(1L)).thenReturn(Optional.of(jobOffer));
        when(jobApplicationRepository.save(any(JobApplication.class))).thenReturn(savedApplication);

        JobApplicationResponse result = jobApplicationService.createApplication(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getApplicationDate()).isEqualTo(LocalDate.of(2026, 6, 1));
        assertThat(result.getStatus()).isEqualTo(ApplicationStatus.ENVOYEE);
        assertThat(result.getJobOfferId()).isEqualTo(1L);
        assertThat(result.getJobOfferTitle()).isEqualTo("Java Backend Developer");
        assertThat(result.getCompanyName()).isEqualTo("Capgemini");

        verify(jobOfferRepository).findById(1L);
        verify(jobApplicationRepository).save(any(JobApplication.class));
    }

    @Test
    void createApplication_whenDateIsNull_shouldUseCurrentDate() {
        Company company = createCompany();
        JobOffer jobOffer = createJobOffer(company);

        JobApplicationRequest request = new JobApplicationRequest();
        request.setApplicationDate(null);
        request.setStatus(ApplicationStatus.ENVOYEE);
        request.setNotes("Applied today");
        request.setJobOfferId(1L);

        JobApplication savedApplication = new JobApplication(
                1L,
                LocalDate.now(),
                ApplicationStatus.ENVOYEE,
                "Applied today",
                jobOffer
        );

        when(jobOfferRepository.findById(1L)).thenReturn(Optional.of(jobOffer));
        when(jobApplicationRepository.save(any(JobApplication.class))).thenReturn(savedApplication);

        JobApplicationResponse result = jobApplicationService.createApplication(request);

        assertThat(result.getApplicationDate()).isEqualTo(LocalDate.now());

        verify(jobOfferRepository).findById(1L);
        verify(jobApplicationRepository).save(any(JobApplication.class));
    }

    @Test
    void createApplication_whenJobOfferDoesNotExist_shouldThrowResourceNotFoundException() {
        JobApplicationRequest request = new JobApplicationRequest();
        request.setApplicationDate(LocalDate.of(2026, 6, 1));
        request.setStatus(ApplicationStatus.ENVOYEE);
        request.setNotes("Applied on company website");
        request.setJobOfferId(99L);

        when(jobOfferRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jobApplicationService.createApplication(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Job offer not found with id: 99");

        verify(jobOfferRepository).findById(99L);
        verify(jobApplicationRepository, never()).save(any(JobApplication.class));
    }

    @Test
    void updateApplication_whenApplicationAndJobOfferExist_shouldUpdateApplication() {
        Company company = createCompany();
        JobOffer jobOffer = createJobOffer(company);

        JobApplication existingApplication = new JobApplication(
                1L,
                LocalDate.of(2026, 6, 1),
                ApplicationStatus.ENVOYEE,
                "Old notes",
                jobOffer
        );

        JobApplicationRequest request = new JobApplicationRequest();
        request.setApplicationDate(LocalDate.of(2026, 6, 2));
        request.setStatus(ApplicationStatus.ENTRETIEN_RH);
        request.setNotes("HR interview planned");
        request.setJobOfferId(1L);

        JobApplication updatedApplication = new JobApplication(
                1L,
                LocalDate.of(2026, 6, 2),
                ApplicationStatus.ENTRETIEN_RH,
                "HR interview planned",
                jobOffer
        );

        when(jobApplicationRepository.findById(1L)).thenReturn(Optional.of(existingApplication));
        when(jobOfferRepository.findById(1L)).thenReturn(Optional.of(jobOffer));
        when(jobApplicationRepository.save(existingApplication)).thenReturn(updatedApplication);

        JobApplicationResponse result = jobApplicationService.updateApplication(1L, request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getApplicationDate()).isEqualTo(LocalDate.of(2026, 6, 2));
        assertThat(result.getStatus()).isEqualTo(ApplicationStatus.ENTRETIEN_RH);
        assertThat(result.getNotes()).isEqualTo("HR interview planned");

        verify(jobApplicationRepository).findById(1L);
        verify(jobOfferRepository).findById(1L);
        verify(jobApplicationRepository).save(existingApplication);
    }

    @Test
    void updateApplication_whenApplicationDoesNotExist_shouldThrowResourceNotFoundException() {
        JobApplicationRequest request = new JobApplicationRequest();
        request.setApplicationDate(LocalDate.of(2026, 6, 2));
        request.setStatus(ApplicationStatus.ENTRETIEN_RH);
        request.setJobOfferId(1L);

        when(jobApplicationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jobApplicationService.updateApplication(99L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Job application not found with id: 99");

        verify(jobApplicationRepository).findById(99L);
        verify(jobOfferRepository, never()).findById(anyLong());
        verify(jobApplicationRepository, never()).save(any(JobApplication.class));
    }

    @Test
    void updateApplicationStatus_whenApplicationExists_shouldUpdateStatus() {
        Company company = createCompany();
        JobOffer jobOffer = createJobOffer(company);

        JobApplication existingApplication = new JobApplication(
                1L,
                LocalDate.of(2026, 6, 1),
                ApplicationStatus.ENVOYEE,
                "Applied on company website",
                jobOffer
        );

        JobApplication updatedApplication = new JobApplication(
                1L,
                LocalDate.of(2026, 6, 1),
                ApplicationStatus.ENTRETIEN_RH,
                "Applied on company website",
                jobOffer
        );

        JobApplicationStatusUpdateRequest request = new JobApplicationStatusUpdateRequest();
        request.setStatus(ApplicationStatus.ENTRETIEN_RH);

        when(jobApplicationRepository.findById(1L)).thenReturn(Optional.of(existingApplication));
        when(jobApplicationRepository.save(existingApplication)).thenReturn(updatedApplication);

        JobApplicationResponse result = jobApplicationService.updateApplicationStatus(1L, request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStatus()).isEqualTo(ApplicationStatus.ENTRETIEN_RH);

        verify(jobApplicationRepository).findById(1L);
        verify(jobApplicationRepository).save(existingApplication);
    }

    @Test
    void deleteApplication_whenApplicationExists_shouldDeleteApplication() {
        when(jobApplicationRepository.existsById(1L)).thenReturn(true);

        jobApplicationService.deleteApplication(1L);

        verify(jobApplicationRepository).existsById(1L);
        verify(jobApplicationRepository).deleteById(1L);
    }

    @Test
    void deleteApplication_whenApplicationDoesNotExist_shouldThrowResourceNotFoundException() {
        when(jobApplicationRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> jobApplicationService.deleteApplication(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Job application not found with id: 99");

        verify(jobApplicationRepository).existsById(99L);
        verify(jobApplicationRepository, never()).deleteById(99L);
    }

    private Company createCompany() {
        return new Company(1L, "Capgemini", "Casablanca", "https://www.capgemini.com");
    }

    private JobOffer createJobOffer(Company company) {
        return new JobOffer(
                1L,
                "Java Backend Developer",
                "Build REST APIs",
                "Java, Spring Boot",
                BigDecimal.valueOf(45000),
                company
        );
    }
}