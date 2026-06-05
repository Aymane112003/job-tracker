package org.aymane.jobtracker.company;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(length = 100)
    private String city;

    @Column(length = 255)
    private String website;

    public Company() {
    }

    public Company(Long id, String name, String city, String website) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.website = website;
    }
}