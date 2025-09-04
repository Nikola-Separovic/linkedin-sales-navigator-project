package com.myproject.linkedin.repository;

import com.myproject.linkedin.model.LinkedInProfile;
import com.myproject.linkedin.model.enums.ValidationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for LinkedIn Profile entity
 * Provides data access methods for profile management operations
 */
@Repository
public interface LinkedInProfileRepository extends JpaRepository<LinkedInProfile, Long> {

    /**
     * Find profiles by company name
     */
    List<LinkedInProfile> findByCompanyContainingIgnoreCase(String company);

    /**
     * Find profiles by location
     */
    List<LinkedInProfile> findByLocationContainingIgnoreCase(String location);

    /**
     * Find profiles by industry
     */
    List<LinkedInProfile> findByIndustryContainingIgnoreCase(String industry);

    /**
     * Find profiles by validation type
     */
    List<LinkedInProfile> findByValidatorType(ValidationType validatorType);

    /**
     * Search profiles by multiple criteria
     */
    @Query("SELECT p FROM LinkedInProfile p WHERE " +
           "(:company IS NULL OR p.company LIKE %:company%) AND " +
           "(:location IS NULL OR p.location LIKE %:location%) AND " +
           "(:industry IS NULL OR p.industry LIKE %:industry%)")
    List<LinkedInProfile> searchProfiles(@Param("company") String company,
                                       @Param("location") String location,
                                       @Param("industry") String industry);
} 