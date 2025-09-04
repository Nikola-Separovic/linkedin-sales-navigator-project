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
 * LinkedIn Profile entity representing a professional profile from LinkedIn Sales Navigator
 * This entity stores profile information including name, title, company, and location
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "linkedin_profiles")
public class LinkedInProfile {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "headline", nullable = false)
    private String headline;

    @Column(name = "company", nullable = false)
    private String company;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "industry", nullable = true)
    private String industry;

    @Column(name = "profile_url", nullable = false)
    private String profileUrl;

    @Column(name = "xml_content", nullable = false, columnDefinition = "TEXT")
    private String xmlContent;

    @Enumerated(STRING)
    @Column(name = "validator_type", nullable = false)
    private ValidationType validatorType;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public LinkedInProfile(String fullName, String headline, String company, String location, 
                         String industry, String profileUrl, String xmlContent, ValidationType validatorType) {
        this.fullName = fullName;
        this.headline = headline;
        this.company = company;
        this.location = location;
        this.industry = industry;
        this.profileUrl = profileUrl;
        this.xmlContent = xmlContent;
        this.validatorType = validatorType;
    }
} 