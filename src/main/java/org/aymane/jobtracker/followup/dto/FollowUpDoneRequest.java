package org.aymane.jobtracker.followup.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FollowUpDoneRequest {

    @NotNull(message = "Done value is required")
    private Boolean done;
}