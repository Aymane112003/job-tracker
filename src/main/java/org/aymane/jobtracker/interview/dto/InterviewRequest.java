package org.aymane.jobtracker.interview.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.aymane.jobtracker.interview.InterviewType;

import java.time.LocalDateTime;

@Getter
@Setter
public class InterviewRequest {

    @NotNull(message = "Interview date and time is required")
    private LocalDateTime interviewDateTime;

    @NotNull(message = "Interview type is required")
    private InterviewType type;

    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    private String notes;

    @NotNull(message = "Job application id is required")
    private Long jobApplicationId;
}