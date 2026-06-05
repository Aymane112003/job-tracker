package org.aymane.jobtracker.jobapplication;

import jakarta.validation.Valid;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationRequest;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationResponse;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationStatusUpdateRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/applications")
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;

    public JobApplicationController(JobApplicationService jobApplicationService) {
        this.jobApplicationService = jobApplicationService;
    }

    @GetMapping
    public ResponseEntity<List<JobApplicationResponse>> getApplications() {
        return ResponseEntity.ok(jobApplicationService.getApplications());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> getApplication(@PathVariable Long id) {
        return ResponseEntity.ok(jobApplicationService.getApplication(id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<JobApplicationResponse>> getApplicationsByStatus(
            @PathVariable ApplicationStatus status
    ) {
        return ResponseEntity.ok(jobApplicationService.getApplicationsByStatus(status));
    }

    @PostMapping
    public ResponseEntity<JobApplicationResponse> createApplication(
            @Valid @RequestBody JobApplicationRequest request
    ) {
        JobApplicationResponse response = jobApplicationService.createApplication(request);

        URI location = URI.create("/applications/" + response.getId());

        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> updateApplication(
            @PathVariable Long id,
            @Valid @RequestBody JobApplicationRequest request
    ) {
        return ResponseEntity.ok(jobApplicationService.updateApplication(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<JobApplicationResponse> updateApplicationStatus(
            @PathVariable Long id,
            @Valid @RequestBody JobApplicationStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(jobApplicationService.updateApplicationStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApplication(@PathVariable Long id) {
        jobApplicationService.deleteApplication(id);

        return ResponseEntity.noContent().build();
    }
}