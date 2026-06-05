package org.aymane.jobtracker.joboffer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class JobOfferRequest {

    @NotBlank(message = "Job offer title is required")
    @Size(min = 2, max = 150, message = "Job offer title must be between 2 and 150 characters")
    private String title;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @Size(max = 500, message = "Technologies must not exceed 500 characters")
    private String technologies;

    @PositiveOrZero(message = "Salary must be positive or zero")
    private BigDecimal salary;

    @NotNull(message = "Company id is required")
    private Long companyId;
}