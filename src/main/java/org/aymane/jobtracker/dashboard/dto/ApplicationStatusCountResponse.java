package org.aymane.jobtracker.dashboard.dto;

import lombok.Getter;
import lombok.Setter;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;

@Getter
@Setter
public class ApplicationStatusCountResponse {

    private ApplicationStatus status;
    private long count;

    public ApplicationStatusCountResponse() {
    }

    public ApplicationStatusCountResponse(ApplicationStatus status, long count) {
        this.status = status;
        this.count = count;
    }
}