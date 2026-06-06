package org.aymane.jobtracker.dashboard.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardSummaryResponse {

    private long totalApplications;
    private long applicationsInProgress;
    private long acceptedApplications;
    private long rejectedApplications;
    private long todoFollowUps;
    private long upcomingInterviews;

    public DashboardSummaryResponse() {
    }

    public DashboardSummaryResponse(
            long totalApplications,
            long applicationsInProgress,
            long acceptedApplications,
            long rejectedApplications,
            long todoFollowUps,
            long upcomingInterviews
    ) {
        this.totalApplications = totalApplications;
        this.applicationsInProgress = applicationsInProgress;
        this.acceptedApplications = acceptedApplications;
        this.rejectedApplications = rejectedApplications;
        this.todoFollowUps = todoFollowUps;
        this.upcomingInterviews = upcomingInterviews;
    }
}