package com.myproject.linkedin.repository;

import com.myproject.linkedin.model.LinkedInJob;
import com.myproject.linkedin.model.enums.ValidationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for LinkedIn Job entity
 * Provides data access methods for job management operations
 */
@Repository
public interface LinkedInJobRepository extends JpaRepository<LinkedInJob, Long> {

    /**
     * Find jobs by company name
     */
    List<LinkedInJob> findByCompanyContainingIgnoreCase(String company);

    /**
     * Find jobs by location
     */
    List<LinkedInJob> findByLocationContainingIgnoreCase(String location);

    /**
     * Find jobs by job type
     */
    List<LinkedInJob> findByJobTypeContainingIgnoreCase(String jobType);

    /**
     * Find jobs by experience level
     */
    List<LinkedInJob> findByExperienceLevelContainingIgnoreCase(String experienceLevel);

    /**
     * Find jobs by validation type
     */
    List<LinkedInJob> findByValidatorType(ValidationType validatorType);

    /**
     * Search jobs by multiple criteria
     */
    @Query("SELECT j FROM LinkedInJob j WHERE " +
           "(:company IS NULL OR j.company LIKE %:company%) AND " +
           "(:location IS NULL OR j.location LIKE %:location%) AND " +
           "(:jobType IS NULL OR j.jobType LIKE %:jobType%) AND " +
           "(:experienceLevel IS NULL OR j.experienceLevel LIKE %:experienceLevel%)")
    List<LinkedInJob> searchJobs(@Param("company") String company,
                                @Param("location") String location,
                                @Param("jobType") String jobType,
                                @Param("experienceLevel") String experienceLevel);
} 