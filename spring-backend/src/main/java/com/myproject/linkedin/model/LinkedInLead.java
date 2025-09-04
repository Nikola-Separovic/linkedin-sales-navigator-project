package com.myproject.linkedin.model;

import com.myproject.linkedin.model.enums.ValidationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

import static jakarta.persistence.EnumType.STRING;
import static jakarta.persistence.GenerationType.IDENTITY;

/**
 * LinkedIn Lead entity representing sales leads from LinkedIn Sales Navigator
 * This entity stores lead information including contact details and company information
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "linkedin_leads")
public class LinkedInLead {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "email", nullable = true)
    private String email;

    @Column(name = "phone", nullable = true)
    private String phone;

    @Column(name = "company", nullable = false)
    private String company;

    @Column(name = "job_title", nullable = false)
    private String jobTitle;

    @Column(name = "industry", nullable = true)
    private String industry;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "lead_score", nullable = true)
    private Integer leadScore;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "xml_content", nullable = false, columnDefinition = "TEXT")
    private String xmlContent;

    @Enumerated(STRING)
    @Column(name = "validator_type", nullable = false)
    private ValidationType validatorType;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public LinkedInLead(String firstName, String lastName, String email, String phone,
                       String company, String jobTitle, String industry, String location,
                       Integer leadScore, String status, String xmlContent, ValidationType validatorType) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.company = company;
        this.jobTitle = jobTitle;
        this.industry = industry;
        this.location = location;
        this.leadScore = leadScore;
        this.status = status;
        this.xmlContent = xmlContent;
        this.validatorType = validatorType;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
} 