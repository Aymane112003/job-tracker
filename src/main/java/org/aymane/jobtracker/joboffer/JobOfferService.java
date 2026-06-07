package org.aymane.jobtracker.joboffer;

import lombok.extern.slf4j.Slf4j;
import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.company.Company;
import org.aymane.jobtracker.company.CompanyRepository;
import org.aymane.jobtracker.joboffer.dto.JobOfferRequest;
import org.aymane.jobtracker.joboffer.dto.JobOfferResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
public class JobOfferService {

    private final JobOfferRepository jobOfferRepository;
    private final CompanyRepository companyRepository;

    public JobOfferService(JobOfferRepository jobOfferRepository, CompanyRepository companyRepository) {
        this.jobOfferRepository = jobOfferRepository;
        this.companyRepository = companyRepository;
    }

    public List<JobOfferResponse> getJobOffers() {
        return jobOfferRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<JobOfferResponse> getJobOffersByCompany(Long companyId) {
        if (!companyRepository.existsById(companyId)) {
            throw new ResourceNotFoundException("Company not found with id: " + companyId);
        }

        return jobOfferRepository.findByCompanyId(companyId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public JobOfferResponse getJobOffer(Long id) {
        JobOffer jobOffer = findJobOfferById(id);

        return mapToResponse(jobOffer);
    }

    @Transactional
    public JobOfferResponse createJobOffer(JobOfferRequest request) {
        Company company = findCompanyById(request.getCompanyId());

        JobOffer jobOffer = new JobOffer();
        jobOffer.setTitle(request.getTitle());
        jobOffer.setDescription(request.getDescription());
        jobOffer.setTechnologies(request.getTechnologies());
        jobOffer.setSalary(request.getSalary());
        jobOffer.setCompany(company);

        JobOffer createdJobOffer = jobOfferRepository.save(jobOffer);

        log.info("Job offer created with id: {}", createdJobOffer.getId());

        return mapToResponse(createdJobOffer);
    }

    @Transactional
    public JobOfferResponse updateJobOffer(Long id, JobOfferRequest request) {
        JobOffer jobOffer = findJobOfferById(id);
        Company company = findCompanyById(request.getCompanyId());

        jobOffer.setTitle(request.getTitle());
        jobOffer.setDescription(request.getDescription());
        jobOffer.setTechnologies(request.getTechnologies());
        jobOffer.setSalary(request.getSalary());
        jobOffer.setCompany(company);

        JobOffer updatedJobOffer = jobOfferRepository.save(jobOffer);

        log.info("Job offer updated with id: {}", updatedJobOffer.getId());

        return mapToResponse(updatedJobOffer);
    }

    @Transactional
    public void deleteJobOffer(Long id) {
        if (!jobOfferRepository.existsById(id)) {
            throw new ResourceNotFoundException("Job offer not found with id: " + id);
        }

        jobOfferRepository.deleteById(id);

        log.info("Job offer deleted with id: {}", id);
    }

    private JobOffer findJobOfferById(Long id) {
        return jobOfferRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job offer not found with id: " + id));
    }

    private Company findCompanyById(Long companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
    }

    private JobOfferResponse mapToResponse(JobOffer jobOffer) {
        return new JobOfferResponse(
                jobOffer.getId(),
                jobOffer.getTitle(),
                jobOffer.getDescription(),
                jobOffer.getTechnologies(),
                jobOffer.getSalary(),
                jobOffer.getCompany().getId(),
                jobOffer.getCompany().getName()
        );
    }
}