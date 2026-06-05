package org.aymane.jobtracker.followup.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class FollowUpRequest {

    @NotNull(message = "Planned date is required")
    private LocalDate plannedDate;

    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    private String notes;

    @NotNull(message = "Job application id is required")
    private Long jobApplicationId;
}