package org.aymane.jobtracker.followup.dto;

import lombok.Getter;
import lombok.Setter;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;

import java.time.LocalDate;

@Getter
@Setter
public class FollowUpResponse {

    private Long id;
    private LocalDate plannedDate;
    private boolean done;
    private LocalDate doneDate;
    private String notes;

    private Long jobApplicationId;
    private ApplicationStatus applicationStatus;

    private Long jobOfferId;
    private String jobOfferTitle;

    private Long companyId;
    private String companyName;

    public FollowUpResponse() {
    }

    public FollowUpResponse(
            Long id,
            LocalDate plannedDate,
            boolean done,
            LocalDate doneDate,
            String notes,
            Long jobApplicationId,
            ApplicationStatus applicationStatus,
            Long jobOfferId,
            String jobOfferTitle,
            Long companyId,
            String companyName
    ) {
        this.id = id;
        this.plannedDate = plannedDate;
        this.done = done;
        this.doneDate = doneDate;
        this.notes = notes;
        this.jobApplicationId = jobApplicationId;
        this.applicationStatus = applicationStatus;
        this.jobOfferId = jobOfferId;
        this.jobOfferTitle = jobOfferTitle;
        this.companyId = companyId;
        this.companyName = companyName;
    }
}