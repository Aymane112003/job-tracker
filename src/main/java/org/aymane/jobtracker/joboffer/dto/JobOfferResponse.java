package org.aymane.jobtracker.joboffer.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class JobOfferResponse {

    private Long id;
    private String title;
    private String description;
    private String technologies;
    private BigDecimal salary;
    private Long companyId;
    private String companyName;

    public JobOfferResponse() {
    }

    public JobOfferResponse(
            Long id,
            String title,
            String description,
            String technologies,
            BigDecimal salary,
            Long companyId,
            String companyName
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.technologies = technologies;
        this.salary = salary;
        this.companyId = companyId;
        this.companyName = companyName;
    }
}