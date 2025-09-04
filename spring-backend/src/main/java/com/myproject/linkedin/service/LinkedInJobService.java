package com.myproject.linkedin.service;

import com.myproject.linkedin.model.LinkedInJob;
import com.myproject.linkedin.repository.LinkedInJobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for LinkedIn Job business logic
 * Handles job operations and data processing
 */
@Service
public class LinkedInJobService {

    @Autowired
    private LinkedInJobRepository jobRepository;

    /**
     * Retrieves all jobs from the database
     */
    public List<LinkedInJob> getAllJobs() {
        return jobRepository.findAll();
    }

    /**
     * Retrieves a job by its ID
     */
    public LinkedInJob getJobById(Long id) {
        Optional<LinkedInJob> job = jobRepository.findById(id);
        return job.orElse(null);
    }

    /**
     * Creates a new job
     */
    public LinkedInJob createJob(LinkedInJob job) {
        return jobRepository.save(job);
    }

    /**
     * Updates an existing job
     */
    public LinkedInJob updateJob(LinkedInJob job) {
        if (jobRepository.existsById(job.getId())) {
            return jobRepository.save(job);
        }
        return null;
    }

    /**
     * Deletes a job by ID
     */
    public boolean deleteJob(Long id) {
        if (jobRepository.existsById(id)) {
            jobRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Searches jobs by multiple criteria
     */
    public List<LinkedInJob> searchJobs(String company, String location, String jobType, String experienceLevel) {
        return jobRepository.searchJobs(company, location, jobType, experienceLevel);
    }

    /**
     * Finds jobs by company name
     */
    public List<LinkedInJob> findByCompany(String company) {
        return jobRepository.findByCompanyContainingIgnoreCase(company);
    }

    /**
     * Finds jobs by location
     */
    public List<LinkedInJob> findByLocation(String location) {
        return jobRepository.findByLocationContainingIgnoreCase(location);
    }

    /**
     * Finds jobs by job type
     */
    public List<LinkedInJob> findByJobType(String jobType) {
        return jobRepository.findByJobTypeContainingIgnoreCase(jobType);
    }

    /**
     * Finds jobs by experience level
     */
    public List<LinkedInJob> findByExperienceLevel(String experienceLevel) {
        return jobRepository.findByExperienceLevelContainingIgnoreCase(experienceLevel);
    }
} 