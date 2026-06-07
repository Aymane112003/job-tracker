package org.aymane.jobtracker.interview;

import lombok.extern.slf4j.Slf4j;
import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.interview.dto.InterviewRequest;
import org.aymane.jobtracker.interview.dto.InterviewResponse;
import org.aymane.jobtracker.jobapplication.JobApplication;
import org.aymane.jobtracker.jobapplication.JobApplicationRepository;
import org.aymane.jobtracker.joboffer.JobOffer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final JobApplicationRepository jobApplicationRepository;

    public InterviewService(
            InterviewRepository interviewRepository,
            JobApplicationRepository jobApplicationRepository
    ) {
        this.interviewRepository = interviewRepository;
        this.jobApplicationRepository = jobApplicationRepository;
    }

    public List<InterviewResponse> getInterviews() {
        return interviewRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public InterviewResponse getInterview(Long id) {
        Interview interview = findInterviewById(id);

        return mapToResponse(interview);
    }

    public List<InterviewResponse> getInterviewsByApplication(Long applicationId) {
        if (!jobApplicationRepository.existsById(applicationId)) {
            throw new ResourceNotFoundException("Job application not found with id: " + applicationId);
        }

        return interviewRepository.findByJobApplicationId(applicationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public InterviewResponse createInterview(InterviewRequest request) {
        JobApplication jobApplication = findJobApplicationById(request.getJobApplicationId());

        Interview interview = new Interview();
        interview.setInterviewDateTime(request.getInterviewDateTime());
        interview.setType(request.getType());
        interview.setNotes(request.getNotes());
        interview.setJobApplication(jobApplication);

        Interview createdInterview = interviewRepository.save(interview);

        log.info("Interview created with id: {}", createdInterview.getId());

        return mapToResponse(createdInterview);
    }

    @Transactional
    public InterviewResponse updateInterview(Long id, InterviewRequest request) {
        Interview interview = findInterviewById(id);
        JobApplication jobApplication = findJobApplicationById(request.getJobApplicationId());

        interview.setInterviewDateTime(request.getInterviewDateTime());
        interview.setType(request.getType());
        interview.setNotes(request.getNotes());
        interview.setJobApplication(jobApplication);

        Interview updatedInterview = interviewRepository.save(interview);

        log.info("Interview updated with id: {}", updatedInterview.getId());

        return mapToResponse(updatedInterview);
    }

    @Transactional
    public void deleteInterview(Long id) {
        if (!interviewRepository.existsById(id)) {
            throw new ResourceNotFoundException("Interview not found with id: " + id);
        }

        interviewRepository.deleteById(id);

        log.info("Interview deleted with id: {}", id);
    }

    private Interview findInterviewById(Long id) {
        return interviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with id: " + id));
    }

    private JobApplication findJobApplicationById(Long applicationId) {
        return jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Job application not found with id: " + applicationId));
    }

    private InterviewResponse mapToResponse(Interview interview) {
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
}