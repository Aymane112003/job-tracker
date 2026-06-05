package org.aymane.jobtracker.followup;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.aymane.jobtracker.jobapplication.JobApplication;

import java.time.LocalDate;

@Getter
@Setter
@Entity
public class FollowUp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate plannedDate;

    @Column(nullable = false)
    private boolean done = false;

    private LocalDate doneDate;

    @Column(length = 2000)
    private String notes;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "job_application_id", nullable = false)
    private JobApplication jobApplication;

    public FollowUp() {
    }

    public FollowUp(
            Long id,
            LocalDate plannedDate,
            boolean done,
            LocalDate doneDate,
            String notes,
            JobApplication jobApplication
    ) {
        this.id = id;
        this.plannedDate = plannedDate;
        this.done = done;
        this.doneDate = doneDate;
        this.notes = notes;
        this.jobApplication = jobApplication;
    }
}