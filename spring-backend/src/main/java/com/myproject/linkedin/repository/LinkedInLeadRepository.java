package com.myproject.linkedin.repository;

import com.myproject.linkedin.model.LinkedInLead;
import com.myproject.linkedin.model.enums.ValidationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for LinkedIn Lead entity
 * Provides data access methods for lead management operations
 */
@Repository
public interface LinkedInLeadRepository extends JpaRepository<LinkedInLead, Long> {

    /**
     * Find leads by company name
     */
    List<LinkedInLead> findByCompanyContainingIgnoreCase(String company);

    /**
     * Find leads by location
     */
    List<LinkedInLead> findByLocationContainingIgnoreCase(String location);

    /**
     * Find leads by industry
     */
    List<LinkedInLead> findByIndustryContainingIgnoreCase(String industry);

    /**
     * Find leads by status
     */
    List<LinkedInLead> findByStatusContainingIgnoreCase(String status);

    /**
     * Find leads by validation type
     */
    List<LinkedInLead> findByValidatorType(ValidationType validatorType);

    /**
     * Find leads by lead score range
     */
    List<LinkedInLead> findByLeadScoreBetween(Integer minScore, Integer maxScore);

    /**
     * Search leads by multiple criteria
     */
    @Query("SELECT l FROM LinkedInLead l WHERE " +
           "(:company IS NULL OR l.company LIKE %:company%) AND " +
           "(:location IS NULL OR l.location LIKE %:location%) AND " +
           "(:industry IS NULL OR l.industry LIKE %:industry%) AND " +
           "(:status IS NULL OR l.status LIKE %:status%)")
    List<LinkedInLead> searchLeads(@Param("company") String company,
                                  @Param("location") String location,
                                  @Param("industry") String industry,
                                  @Param("status") String status);
} 