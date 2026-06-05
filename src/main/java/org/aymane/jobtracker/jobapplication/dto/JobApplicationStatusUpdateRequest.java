package org.aymane.jobtracker.jobapplication.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;

@Getter
@Setter
public class JobApplicationStatusUpdateRequest {

    @NotNull(message = "Application status is required")
    private ApplicationStatus status;
}