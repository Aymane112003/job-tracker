package org.aymane.jobtracker.joboffer;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.aymane.jobtracker.company.Company;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
public class JobOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 150, nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 500)
    private String technologies;

    @Column(precision = 10, scale = 2)
    private BigDecimal salary;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    public JobOffer() {
    }

    public JobOffer(Long id, String title, String description, String technologies, BigDecimal salary, Company company) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.technologies = technologies;
        this.salary = salary;
        this.company = company;
    }
}