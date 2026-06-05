package org.aymane.jobtracker.jobapplication.dto;

import lombok.Getter;
import lombok.Setter;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;

import java.time.LocalDate;

@Getter
@Setter
public class JobApplicationResponse {

    private Long id;
    private LocalDate applicationDate;
    private ApplicationStatus status;
    private String notes;

    private Long jobOfferId;
    private String jobOfferTitle;

    private Long companyId;
    private String companyName;

    public JobApplicationResponse() {
    }

    public JobApplicationResponse(
            Long id,
            LocalDate applicationDate,
            ApplicationStatus status,
            String notes,
            Long jobOfferId,
            String jobOfferTitle,
            Long companyId,
            String companyName
    ) {
        this.id = id;
        this.applicationDate = applicationDate;
        this.status = status;
        this.notes = notes;
        this.jobOfferId = jobOfferId;
        this.jobOfferTitle = jobOfferTitle;
        this.companyId = companyId;
        this.companyName = companyName;
    }
}