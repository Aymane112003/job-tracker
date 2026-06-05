package org.aymane.jobtracker.jobapplication.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;

import java.time.LocalDate;

@Getter
@Setter
public class JobApplicationRequest {

    @PastOrPresent(message = "Application date must be in the past or today")
    private LocalDate applicationDate;

    @NotNull(message = "Application status is required")
    private ApplicationStatus status;

    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    private String notes;

    @NotNull(message = "Job offer id is required")
    private Long jobOfferId;
}