package org.aymane.jobtracker.interview.dto;

import lombok.Getter;
import lombok.Setter;
import org.aymane.jobtracker.interview.InterviewType;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;

import java.time.LocalDateTime;

@Getter
@Setter
public class InterviewResponse {

    private Long id;
    private LocalDateTime interviewDateTime;
    private InterviewType type;
    private String notes;

    private Long jobApplicationId;
    private ApplicationStatus applicationStatus;

    private Long jobOfferId;
    private String jobOfferTitle;

    private Long companyId;
    private String companyName;

    public InterviewResponse() {
    }

    public InterviewResponse(
            Long id,
            LocalDateTime interviewDateTime,
            InterviewType type,
            String notes,
            Long jobApplicationId,
            ApplicationStatus applicationStatus,
            Long jobOfferId,
            String jobOfferTitle,
            Long companyId,
            String companyName
    ) {
        this.id = id;
        this.interviewDateTime = interviewDateTime;
        this.type = type;
        this.notes = notes;
        this.jobApplicationId = jobApplicationId;
        this.applicationStatus = applicationStatus;
        this.jobOfferId = jobOfferId;
        this.jobOfferTitle = jobOfferTitle;
        this.companyId = companyId;
        this.companyName = companyName;
    }
}