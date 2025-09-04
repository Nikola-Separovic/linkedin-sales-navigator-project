package com.myproject.linkedin.model;

import com.myproject.linkedin.model.enums.ValidationType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * Fact entity for storing useless facts from external API
 * Maps to the Uselessfacts API response structure
 */
@Entity
@Table(name = "facts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fact {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String externalId; // API fact ID
    
    @Column(columnDefinition = "TEXT")
    private String text; // The fact text
    
    private String source; // Source of the fact
    
    private String sourceUrl; // URL to the source
    
    private String language; // Language of the fact
    
    private String permalink; // API permalink
    
    @Column(columnDefinition = "TEXT")
    private String xmlContent; // XML representation for validation
    
    @Enumerated(EnumType.STRING)
    private ValidationType validatorType; // XSD or RNG validation
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
