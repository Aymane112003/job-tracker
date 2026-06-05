package org.aymane.jobtracker.joboffer;

import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.company.Company;
import org.aymane.jobtracker.company.CompanyRepository;
import org.aymane.jobtracker.joboffer.dto.JobOfferRequest;
import org.aymane.jobtracker.joboffer.dto.JobOfferResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobOfferServiceTest {

    @Mock
    private JobOfferRepository jobOfferRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private JobOfferService jobOfferService;

    @Test
    void getJobOffers_shouldReturnAllJobOffers() {
        Company company = new Company(1L, "Capgemini", "Casablanca", "https://www.capgemini.com");

        JobOffer offer1 = new JobOffer(
                1L,
                "Java Backend Developer",
                "Build REST APIs",
                "Java, Spring Boot",
                BigDecimal.valueOf(45000),
                company
        );

        JobOffer offer2 = new JobOffer(
                2L,
                "Full Stack Developer",
                "Build web apps",
                "Java, Angular",
                BigDecimal.valueOf(50000),
                company
        );

        when(jobOfferRepository.findAll()).thenReturn(List.of(offer1, offer2));

        List<JobOfferResponse> result = jobOfferService.getJobOffers();

        assertThat(result).hasSize(2);

        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(0).getTitle()).isEqualTo("Java Backend Developer");
        assertThat(result.get(0).getDescription()).isEqualTo("Build REST APIs");
        assertThat(result.get(0).getTechnologies()).isEqualTo("Java, Spring Boot");
        assertThat(result.get(0).getSalary()).isEqualByComparingTo(BigDecimal.valueOf(45000));
        assertThat(result.get(0).getCompanyId()).isEqualTo(1L);
        assertThat(result.get(0).getCompanyName()).isEqualTo("Capgemini");

        verify(jobOfferRepository).findAll();
    }

    @Test
    void getJobOffersByCompany_whenCompanyExists_shouldReturnCompanyJobOffers() {
        Company company = new Company(1L, "Capgemini", "Casablanca", "https://www.capgemini.com");

        JobOffer offer = new JobOffer(
                1L,
                "Java Backend Developer",
                "Build REST APIs",
                "Java, Spring Boot",
                BigDecimal.valueOf(45000),
                company
        );

        when(companyRepository.existsById(1L)).thenReturn(true);
        when(jobOfferRepository.findByCompanyId(1L)).thenReturn(List.of(offer));

        List<JobOfferResponse> result = jobOfferService.getJobOffersByCompany(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCompanyId()).isEqualTo(1L);
        assertThat(result.get(0).getTitle()).isEqualTo("Java Backend Developer");

        verify(companyRepository).existsById(1L);
        verify(jobOfferRepository).findByCompanyId(1L);
    }

    @Test
    void getJobOffersByCompany_whenCompanyDoesNotExist_shouldThrowResourceNotFoundException() {
        when(companyRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> jobOfferService.getJobOffersByCompany(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Company not found with id: 99");

        verify(companyRepository).existsById(99L);
        verify(jobOfferRepository, never()).findByCompanyId(99L);
    }

    @Test
    void getJobOffer_whenJobOfferExists_shouldReturnJobOffer() {
        Company company = new Company(1L, "Capgemini", "Casablanca", "https://www.capgemini.com");

        JobOffer offer = new JobOffer(
                1L,
                "Java Backend Developer",
                "Build REST APIs",
                "Java, Spring Boot",
                BigDecimal.valueOf(45000),
                company
        );

        when(jobOfferRepository.findById(1L)).thenReturn(Optional.of(offer));

        JobOfferResponse result = jobOfferService.getJobOffer(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Java Backend Developer");
        assertThat(result.getCompanyId()).isEqualTo(1L);
        assertThat(result.getCompanyName()).isEqualTo("Capgemini");

        verify(jobOfferRepository).findById(1L);
    }

    @Test
    void getJobOffer_whenJobOfferDoesNotExist_shouldThrowResourceNotFoundException() {
        when(jobOfferRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jobOfferService.getJobOffer(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Job offer not found with id: 99");

        verify(jobOfferRepository).findById(99L);
    }

    @Test
    void createJobOffer_whenCompanyExists_shouldCreateJobOffer() {
        Company company = new Company(1L, "Capgemini", "Casablanca", "https://www.capgemini.com");

        JobOfferRequest request = new JobOfferRequest();
        request.setTitle("Java Backend Developer");
        request.setDescription("Build REST APIs");
        request.setTechnologies("Java, Spring Boot");
        request.setSalary(BigDecimal.valueOf(45000));
        request.setCompanyId(1L);

        JobOffer savedOffer = new JobOffer(
                1L,
                "Java Backend Developer",
                "Build REST APIs",
                "Java, Spring Boot",
                BigDecimal.valueOf(45000),
                company
        );

        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(jobOfferRepository.save(any(JobOffer.class))).thenReturn(savedOffer);

        JobOfferResponse result = jobOfferService.createJobOffer(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Java Backend Developer");
        assertThat(result.getDescription()).isEqualTo("Build REST APIs");
        assertThat(result.getTechnologies()).isEqualTo("Java, Spring Boot");
        assertThat(result.getSalary()).isEqualByComparingTo(BigDecimal.valueOf(45000));
        assertThat(result.getCompanyId()).isEqualTo(1L);
        assertThat(result.getCompanyName()).isEqualTo("Capgemini");

        verify(companyRepository).findById(1L);
        verify(jobOfferRepository).save(any(JobOffer.class));
    }

    @Test
    void createJobOffer_whenCompanyDoesNotExist_shouldThrowResourceNotFoundException() {
        JobOfferRequest request = new JobOfferRequest();
        request.setTitle("Java Backend Developer");
        request.setDescription("Build REST APIs");
        request.setTechnologies("Java, Spring Boot");
        request.setSalary(BigDecimal.valueOf(45000));
        request.setCompanyId(99L);

        when(companyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jobOfferService.createJobOffer(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Company not found with id: 99");

        verify(companyRepository).findById(99L);
        verify(jobOfferRepository, never()).save(any(JobOffer.class));
    }

    @Test
    void updateJobOffer_whenJobOfferAndCompanyExist_shouldUpdateJobOffer() {
        Company oldCompany = new Company(1L, "Old Company", "Paris", "https://old.com");
        Company newCompany = new Company(2L, "Capgemini", "Casablanca", "https://www.capgemini.com");

        JobOffer existingOffer = new JobOffer(
                1L,
                "Old Title",
                "Old Description",
                "Old Tech",
                BigDecimal.valueOf(30000),
                oldCompany
        );

        JobOfferRequest request = new JobOfferRequest();
        request.setTitle("Java Backend Developer");
        request.setDescription("Build REST APIs");
        request.setTechnologies("Java, Spring Boot");
        request.setSalary(BigDecimal.valueOf(45000));
        request.setCompanyId(2L);

        JobOffer updatedOffer = new JobOffer(
                1L,
                "Java Backend Developer",
                "Build REST APIs",
                "Java, Spring Boot",
                BigDecimal.valueOf(45000),
                newCompany
        );

        when(jobOfferRepository.findById(1L)).thenReturn(Optional.of(existingOffer));
        when(companyRepository.findById(2L)).thenReturn(Optional.of(newCompany));
        when(jobOfferRepository.save(existingOffer)).thenReturn(updatedOffer);

        JobOfferResponse result = jobOfferService.updateJobOffer(1L, request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Java Backend Developer");
        assertThat(result.getCompanyId()).isEqualTo(2L);
        assertThat(result.getCompanyName()).isEqualTo("Capgemini");

        verify(jobOfferRepository).findById(1L);
        verify(companyRepository).findById(2L);
        verify(jobOfferRepository).save(existingOffer);
    }

    @Test
    void updateJobOffer_whenJobOfferDoesNotExist_shouldThrowResourceNotFoundException() {
        JobOfferRequest request = new JobOfferRequest();
        request.setTitle("Java Backend Developer");
        request.setCompanyId(1L);

        when(jobOfferRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jobOfferService.updateJobOffer(99L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Job offer not found with id: 99");

        verify(jobOfferRepository).findById(99L);
        verify(companyRepository, never()).findById(anyLong());
        verify(jobOfferRepository, never()).save(any(JobOffer.class));
    }

    @Test
    void deleteJobOffer_whenJobOfferExists_shouldDeleteJobOffer() {
        when(jobOfferRepository.existsById(1L)).thenReturn(true);

        jobOfferService.deleteJobOffer(1L);

        verify(jobOfferRepository).existsById(1L);
        verify(jobOfferRepository).deleteById(1L);
    }

    @Test
    void deleteJobOffer_whenJobOfferDoesNotExist_shouldThrowResourceNotFoundException() {
        when(jobOfferRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> jobOfferService.deleteJobOffer(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Job offer not found with id: 99");

        verify(jobOfferRepository).existsById(99L);
        verify(jobOfferRepository, never()).deleteById(99L);
    }
}