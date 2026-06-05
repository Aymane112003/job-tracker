package org.aymane.jobtracker.followup;

import jakarta.validation.Valid;
import org.aymane.jobtracker.followup.dto.FollowUpDoneRequest;
import org.aymane.jobtracker.followup.dto.FollowUpRequest;
import org.aymane.jobtracker.followup.dto.FollowUpResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/follow-ups")
public class FollowUpController {

    private final FollowUpService followUpService;

    public FollowUpController(FollowUpService followUpService) {
        this.followUpService = followUpService;
    }

    @GetMapping
    public ResponseEntity<List<FollowUpResponse>> getFollowUps() {
        return ResponseEntity.ok(followUpService.getFollowUps());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FollowUpResponse> getFollowUp(@PathVariable Long id) {
        return ResponseEntity.ok(followUpService.getFollowUp(id));
    }

    @GetMapping("/application/{applicationId}")
    public ResponseEntity<List<FollowUpResponse>> getFollowUpsByApplication(
            @PathVariable Long applicationId
    ) {
        return ResponseEntity.ok(followUpService.getFollowUpsByApplication(applicationId));
    }

    @GetMapping("/todo")
    public ResponseEntity<List<FollowUpResponse>> getTodoFollowUps() {
        return ResponseEntity.ok(followUpService.getTodoFollowUps());
    }

    @PostMapping
    public ResponseEntity<FollowUpResponse> createFollowUp(
            @Valid @RequestBody FollowUpRequest request
    ) {
        FollowUpResponse response = followUpService.createFollowUp(request);

        URI location = URI.create("/follow-ups/" + response.getId());

        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FollowUpResponse> updateFollowUp(
            @PathVariable Long id,
            @Valid @RequestBody FollowUpRequest request
    ) {
        return ResponseEntity.ok(followUpService.updateFollowUp(id, request));
    }

    @PatchMapping("/{id}/done")
    public ResponseEntity<FollowUpResponse> updateFollowUpDone(
            @PathVariable Long id,
            @Valid @RequestBody FollowUpDoneRequest request
    ) {
        return ResponseEntity.ok(followUpService.updateFollowUpDone(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFollowUp(@PathVariable Long id) {
        followUpService.deleteFollowUp(id);

        return ResponseEntity.noContent().build();
    }
}