package org.aymane.jobtracker.company.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyResponse {

    private Long id;
    private String name;
    private String city;
    private String website;

    public CompanyResponse() {
    }

    public CompanyResponse(Long id, String name, String city, String website) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.website = website;
    }
}