package org.aymane.jobtracker.company;

import lombok.extern.slf4j.Slf4j;
import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.company.dto.CompanyRequest;
import org.aymane.jobtracker.company.dto.CompanyResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public List<CompanyResponse> getCompanies() {
        return companyRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public CompanyResponse getCompany(Long id) {
        Company company = findCompanyById(id);

        return mapToResponse(company);
    }

    @Transactional
    public CompanyResponse createCompany(CompanyRequest request) {
        Company company = new Company();
        company.setName(request.getName());
        company.setCity(request.getCity());
        company.setWebsite(request.getWebsite());

        Company createdCompany = companyRepository.save(company);

        log.info("Company created with id: {}", createdCompany.getId());

        return mapToResponse(createdCompany);
    }

    @Transactional
    public CompanyResponse updateCompany(Long id, CompanyRequest request) {
        Company company = findCompanyById(id);

        company.setName(request.getName());
        company.setCity(request.getCity());
        company.setWebsite(request.getWebsite());

        Company updatedCompany = companyRepository.save(company);

        log.info("Company updated with id: {}", updatedCompany.getId());

        return mapToResponse(updatedCompany);
    }

    @Transactional
    public void deleteCompany(Long id) {
        if (!companyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Company not found with id: " + id);
        }

        companyRepository.deleteById(id);

        log.info("Company deleted with id: {}", id);
    }

    private Company findCompanyById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
    }

    private CompanyResponse mapToResponse(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getCity(),
                company.getWebsite()
        );
    }
}