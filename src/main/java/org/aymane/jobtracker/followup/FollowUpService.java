package org.aymane.jobtracker.followup;

import lombok.extern.slf4j.Slf4j;
import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.followup.dto.FollowUpDoneRequest;
import org.aymane.jobtracker.followup.dto.FollowUpRequest;
import org.aymane.jobtracker.followup.dto.FollowUpResponse;
import org.aymane.jobtracker.jobapplication.JobApplication;
import org.aymane.jobtracker.jobapplication.JobApplicationRepository;
import org.aymane.jobtracker.joboffer.JobOffer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
public class FollowUpService {

    private final FollowUpRepository followUpRepository;
    private final JobApplicationRepository jobApplicationRepository;

    public FollowUpService(
            FollowUpRepository followUpRepository,
            JobApplicationRepository jobApplicationRepository
    ) {
        this.followUpRepository = followUpRepository;
        this.jobApplicationRepository = jobApplicationRepository;
    }

    public List<FollowUpResponse> getFollowUps() {
        return followUpRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public FollowUpResponse getFollowUp(Long id) {
        FollowUp followUp = findFollowUpById(id);

        return mapToResponse(followUp);
    }

    public List<FollowUpResponse> getFollowUpsByApplication(Long applicationId) {
        if (!jobApplicationRepository.existsById(applicationId)) {
            throw new ResourceNotFoundException("Job application not found with id: " + applicationId);
        }

        return followUpRepository.findByJobApplicationId(applicationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<FollowUpResponse> getTodoFollowUps() {
        return followUpRepository.findByDoneFalseAndPlannedDateLessThanEqual(LocalDate.now())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public FollowUpResponse createFollowUp(FollowUpRequest request) {
        JobApplication jobApplication = findJobApplicationById(request.getJobApplicationId());

        FollowUp followUp = new FollowUp();
        followUp.setPlannedDate(request.getPlannedDate());
        followUp.setDone(false);
        followUp.setDoneDate(null);
        followUp.setNotes(request.getNotes());
        followUp.setJobApplication(jobApplication);

        FollowUp createdFollowUp = followUpRepository.save(followUp);

        log.info("Follow-up created with id: {}", createdFollowUp.getId());

        return mapToResponse(createdFollowUp);
    }

    @Transactional
    public FollowUpResponse updateFollowUp(Long id, FollowUpRequest request) {
        FollowUp followUp = findFollowUpById(id);
        JobApplication jobApplication = findJobApplicationById(request.getJobApplicationId());

        followUp.setPlannedDate(request.getPlannedDate());
        followUp.setNotes(request.getNotes());
        followUp.setJobApplication(jobApplication);

        FollowUp updatedFollowUp = followUpRepository.save(followUp);

        log.info("Follow-up updated with id: {}", updatedFollowUp.getId());

        return mapToResponse(updatedFollowUp);
    }

    @Transactional
    public FollowUpResponse updateFollowUpDone(Long id, FollowUpDoneRequest request) {
        FollowUp followUp = findFollowUpById(id);

        if (Boolean.TRUE.equals(request.getDone())) {
            followUp.setDone(true);
            followUp.setDoneDate(LocalDate.now());
        } else {
            followUp.setDone(false);
            followUp.setDoneDate(null);
        }

        FollowUp updatedFollowUp = followUpRepository.save(followUp);

        log.info("Follow-up done status updated with id: {}", updatedFollowUp.getId());

        return mapToResponse(updatedFollowUp);
    }

    @Transactional
    public void deleteFollowUp(Long id) {
        if (!followUpRepository.existsById(id)) {
            throw new ResourceNotFoundException("Follow-up not found with id: " + id);
        }

        followUpRepository.deleteById(id);

        log.info("Follow-up deleted with id: {}", id);
    }

    private FollowUp findFollowUpById(Long id) {
        return followUpRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Follow-up not found with id: " + id));
    }

    private JobApplication findJobApplicationById(Long applicationId) {
        return jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Job application not found with id: " + applicationId));
    }

    private FollowUpResponse mapToResponse(FollowUp followUp) {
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