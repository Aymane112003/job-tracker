package org.aymane.jobtracker.jobapplication;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.aymane.jobtracker.joboffer.JobOffer;

import java.time.LocalDate;

@Getter
@Setter
@Entity
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate applicationDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private ApplicationStatus status;

    @Column(length = 2000)
    private String notes;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "job_offer_id", nullable = false)
    private JobOffer jobOffer;

    public JobApplication() {
    }

    public JobApplication(Long id, LocalDate applicationDate, ApplicationStatus status, String notes, JobOffer jobOffer) {
        this.id = id;
        this.applicationDate = applicationDate;
        this.status = status;
        this.notes = notes;
        this.jobOffer = jobOffer;
    }
}