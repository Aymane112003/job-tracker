package org.aymane.jobtracker.interview;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.aymane.jobtracker.jobapplication.JobApplication;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime interviewDateTime;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private InterviewType type;

    @Column(length = 2000)
    private String notes;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "job_application_id", nullable = false)
    private JobApplication jobApplication;

    public Interview() {
    }

    public Interview(
            Long id,
            LocalDateTime interviewDateTime,
            InterviewType type,
            String notes,
            JobApplication jobApplication
    ) {
        this.id = id;
        this.interviewDateTime = interviewDateTime;
        this.type = type;
        this.notes = notes;
        this.jobApplication = jobApplication;
    }
}