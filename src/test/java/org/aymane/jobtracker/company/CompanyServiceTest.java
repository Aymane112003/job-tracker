package org.aymane.jobtracker.company;

import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.company.dto.CompanyRequest;
import org.aymane.jobtracker.company.dto.CompanyResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private CompanyService companyService;

    @Test
    void getCompanies_shouldReturnAllCompanies() {
        Company company1 = new Company(1L, "Capgemini", "Casablanca", "https://www.capgemini.com");
        Company company2 = new Company(2L, "Sopra Steria", "Rabat", "https://www.soprasteria.com");

        when(companyRepository.findAll()).thenReturn(List.of(company1, company2));

        List<CompanyResponse> result = companyService.getCompanies();

        assertThat(result).hasSize(2);

        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(0).getName()).isEqualTo("Capgemini");
        assertThat(result.get(0).getCity()).isEqualTo("Casablanca");
        assertThat(result.get(0).getWebsite()).isEqualTo("https://www.capgemini.com");

        assertThat(result.get(1).getId()).isEqualTo(2L);
        assertThat(result.get(1).getName()).isEqualTo("Sopra Steria");
        assertThat(result.get(1).getCity()).isEqualTo("Rabat");
        assertThat(result.get(1).getWebsite()).isEqualTo("https://www.soprasteria.com");

        verify(companyRepository).findAll();
    }

    @Test
    void getCompany_whenCompanyExists_shouldReturnCompany() {
        Company company = new Company(1L, "Capgemini", "Casablanca", "https://www.capgemini.com");

        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));

        CompanyResponse result = companyService.getCompany(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Capgemini");
        assertThat(result.getCity()).isEqualTo("Casablanca");
        assertThat(result.getWebsite()).isEqualTo("https://www.capgemini.com");

        verify(companyRepository).findById(1L);
    }

    @Test
    void getCompany_whenCompanyDoesNotExist_shouldThrowResourceNotFoundException() {
        when(companyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> companyService.getCompany(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Company not found with id: 99");

        verify(companyRepository).findById(99L);
    }

    @Test
    void createCompany_shouldCreateAndReturnCompany() {
        CompanyRequest request = new CompanyRequest();
        request.setName("Capgemini");
        request.setCity("Casablanca");
        request.setWebsite("https://www.capgemini.com");

        Company savedCompany = new Company(1L, "Capgemini", "Casablanca", "https://www.capgemini.com");

        when(companyRepository.save(any(Company.class))).thenReturn(savedCompany);

        CompanyResponse result = companyService.createCompany(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Capgemini");
        assertThat(result.getCity()).isEqualTo("Casablanca");
        assertThat(result.getWebsite()).isEqualTo("https://www.capgemini.com");

        verify(companyRepository).save(any(Company.class));
    }

    @Test
    void updateCompany_whenCompanyExists_shouldUpdateAndReturnCompany() {
        Company existingCompany = new Company(1L, "Old Name", "Old City", "https://old-site.com");

        CompanyRequest request = new CompanyRequest();
        request.setName("Capgemini Maroc");
        request.setCity("Casablanca");
        request.setWebsite("https://www.capgemini.com");

        Company updatedCompany = new Company(1L, "Capgemini Maroc", "Casablanca", "https://www.capgemini.com");

        when(companyRepository.findById(1L)).thenReturn(Optional.of(existingCompany));
        when(companyRepository.save(existingCompany)).thenReturn(updatedCompany);

        CompanyResponse result = companyService.updateCompany(1L, request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Capgemini Maroc");
        assertThat(result.getCity()).isEqualTo("Casablanca");
        assertThat(result.getWebsite()).isEqualTo("https://www.capgemini.com");

        verify(companyRepository).findById(1L);
        verify(companyRepository).save(existingCompany);
    }

    @Test
    void updateCompany_whenCompanyDoesNotExist_shouldThrowResourceNotFoundException() {
        CompanyRequest request = new CompanyRequest();
        request.setName("Capgemini");
        request.setCity("Casablanca");
        request.setWebsite("https://www.capgemini.com");

        when(companyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> companyService.updateCompany(99L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Company not found with id: 99");

        verify(companyRepository).findById(99L);
        verify(companyRepository, never()).save(any(Company.class));
    }

    @Test
    void deleteCompany_whenCompanyExists_shouldDeleteCompany() {
        when(companyRepository.existsById(1L)).thenReturn(true);

        companyService.deleteCompany(1L);

        verify(companyRepository).existsById(1L);
        verify(companyRepository).deleteById(1L);
    }

    @Test
    void deleteCompany_whenCompanyDoesNotExist_shouldThrowResourceNotFoundException() {
        when(companyRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> companyService.deleteCompany(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Company not found with id: 99");

        verify(companyRepository).existsById(99L);
        verify(companyRepository, never()).deleteById(99L);
    }
}