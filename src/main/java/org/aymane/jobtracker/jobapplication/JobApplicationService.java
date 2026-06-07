package org.aymane.jobtracker.jobapplication;

import lombok.extern.slf4j.Slf4j;
import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationRequest;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationResponse;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationStatusUpdateRequest;
import org.aymane.jobtracker.joboffer.JobOffer;
import org.aymane.jobtracker.joboffer.JobOfferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final JobOfferRepository jobOfferRepository;

    public JobApplicationService(
            JobApplicationRepository jobApplicationRepository,
            JobOfferRepository jobOfferRepository
    ) {
        this.jobApplicationRepository = jobApplicationRepository;
        this.jobOfferRepository = jobOfferRepository;
    }

    public List<JobApplicationResponse> getApplications() {
        return jobApplicationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public JobApplicationResponse getApplication(Long id) {
        JobApplication application = findApplicationById(id);

        return mapToResponse(application);
    }

    public List<JobApplicationResponse> getApplicationsByStatus(ApplicationStatus status) {
        return jobApplicationRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public JobApplicationResponse createApplication(JobApplicationRequest request) {
        JobOffer jobOffer = findJobOfferById(request.getJobOfferId());

        JobApplication application = new JobApplication();
        application.setApplicationDate(resolveApplicationDate(request.getApplicationDate()));
        application.setStatus(request.getStatus());
        application.setNotes(request.getNotes());
        application.setJobOffer(jobOffer);

        JobApplication createdApplication = jobApplicationRepository.save(application);

        log.info("Job application created with id: {}", createdApplication.getId());

        return mapToResponse(createdApplication);
    }

    @Transactional
    public JobApplicationResponse updateApplication(Long id, JobApplicationRequest request) {
        JobApplication application = findApplicationById(id);
        JobOffer jobOffer = findJobOfferById(request.getJobOfferId());

        application.setApplicationDate(resolveApplicationDate(request.getApplicationDate()));
        application.setStatus(request.getStatus());
        application.setNotes(request.getNotes());
        application.setJobOffer(jobOffer);

        JobApplication updatedApplication = jobApplicationRepository.save(application);

        log.info("Job application updated with id: {}", updatedApplication.getId());

        return mapToResponse(updatedApplication);
    }

    @Transactional
    public JobApplicationResponse updateApplicationStatus(
            Long id,
            JobApplicationStatusUpdateRequest request
    ) {
        JobApplication application = findApplicationById(id);

        application.setStatus(request.getStatus());

        JobApplication updatedApplication = jobApplicationRepository.save(application);

        log.info("Job application status updated with id: {}", updatedApplication.getId());

        return mapToResponse(updatedApplication);
    }

    @Transactional
    public void deleteApplication(Long id) {
        if (!jobApplicationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Job application not found with id: " + id);
        }

        jobApplicationRepository.deleteById(id);

        log.info("Job application deleted with id: {}", id);
    }

    private JobApplication findApplicationById(Long id) {
        return jobApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job application not found with id: " + id));
    }

    private JobOffer findJobOfferById(Long jobOfferId) {
        return jobOfferRepository.findById(jobOfferId)
                .orElseThrow(() -> new ResourceNotFoundException("Job offer not found with id: " + jobOfferId));
    }

    private LocalDate resolveApplicationDate(LocalDate applicationDate) {
        if (applicationDate == null) {
            return LocalDate.now();
        }

        return applicationDate;
    }

    private JobApplicationResponse mapToResponse(JobApplication application) {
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
}