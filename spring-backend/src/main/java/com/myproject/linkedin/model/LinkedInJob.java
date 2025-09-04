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
 * LinkedIn Job entity representing job postings from LinkedIn Sales Navigator
 * This entity stores job information including title, company, location, and requirements
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "linkedin_jobs")
public class LinkedInJob {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "job_title", nullable = false)
    private String jobTitle;

    @Column(name = "company", nullable = false)
    private String company;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "job_type", nullable = true)
    private String jobType;

    @Column(name = "experience_level", nullable = true)
    private String experienceLevel;

    @Column(name = "description", nullable = true, columnDefinition = "TEXT")
    private String description;

    @Column(name = "requirements", nullable = true, columnDefinition = "TEXT")
    private String requirements;

    @Column(name = "job_url", nullable = false)
    private String jobUrl;

    @Column(name = "xml_content", nullable = false, columnDefinition = "TEXT")
    private String xmlContent;

    @Enumerated(STRING)
    @Column(name = "validator_type", nullable = false)
    private ValidationType validatorType;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public LinkedInJob(String jobTitle, String company, String location, String jobType,
                      String experienceLevel, String description, String requirements, 
                      String jobUrl, String xmlContent, ValidationType validatorType) {
        this.jobTitle = jobTitle;
        this.company = company;
        this.location = location;
        this.jobType = jobType;
        this.experienceLevel = experienceLevel;
        this.description = description;
        this.requirements = requirements;
        this.jobUrl = jobUrl;
        this.xmlContent = xmlContent;
        this.validatorType = validatorType;
    }
} 