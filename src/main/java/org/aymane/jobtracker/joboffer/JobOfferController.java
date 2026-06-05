package org.aymane.jobtracker.joboffer;

import jakarta.validation.Valid;
import org.aymane.jobtracker.joboffer.dto.JobOfferRequest;
import org.aymane.jobtracker.joboffer.dto.JobOfferResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/job-offers")
public class JobOfferController {

    private final JobOfferService jobOfferService;

    public JobOfferController(JobOfferService jobOfferService) {
        this.jobOfferService = jobOfferService;
    }

    @GetMapping
    public ResponseEntity<List<JobOfferResponse>> getJobOffers() {
        return ResponseEntity.ok(jobOfferService.getJobOffers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobOfferResponse> getJobOffer(@PathVariable Long id) {
        return ResponseEntity.ok(jobOfferService.getJobOffer(id));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<JobOfferResponse>> getJobOffersByCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(jobOfferService.getJobOffersByCompany(companyId));
    }

    @PostMapping
    public ResponseEntity<JobOfferResponse> createJobOffer(@Valid @RequestBody JobOfferRequest request) {
        JobOfferResponse response = jobOfferService.createJobOffer(request);

        URI location = URI.create("/job-offers/" + response.getId());

        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobOfferResponse> updateJobOffer(
            @PathVariable Long id,
            @Valid @RequestBody JobOfferRequest request
    ) {
        return ResponseEntity.ok(jobOfferService.updateJobOffer(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJobOffer(@PathVariable Long id) {
        jobOfferService.deleteJobOffer(id);

        return ResponseEntity.noContent().build();
    }
}