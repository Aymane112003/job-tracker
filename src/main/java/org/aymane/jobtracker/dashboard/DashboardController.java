package org.aymane.jobtracker.dashboard;

import org.aymane.jobtracker.dashboard.dto.ApplicationStatusCountResponse;
import org.aymane.jobtracker.dashboard.dto.DashboardSummaryResponse;
import org.aymane.jobtracker.followup.dto.FollowUpResponse;
import org.aymane.jobtracker.interview.dto.InterviewResponse;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getSummary() {
        return ResponseEntity.ok(dashboardService.getSummary());
    }

    @GetMapping("/applications-by-status")
    public ResponseEntity<List<ApplicationStatusCountResponse>> getApplicationsByStatus() {
        return ResponseEntity.ok(dashboardService.getApplicationsByStatus());
    }

    @GetMapping("/applications-in-progress")
    public ResponseEntity<List<JobApplicationResponse>> getApplicationsInProgress() {
        return ResponseEntity.ok(dashboardService.getApplicationsInProgress());
    }

    @GetMapping("/upcoming-interviews")
    public ResponseEntity<List<InterviewResponse>> getUpcomingInterviews() {
        return ResponseEntity.ok(dashboardService.getUpcomingInterviews());
    }

    @GetMapping("/follow-ups-todo")
    public ResponseEntity<List<FollowUpResponse>> getTodoFollowUps() {
        return ResponseEntity.ok(dashboardService.getTodoFollowUps());
    }
}