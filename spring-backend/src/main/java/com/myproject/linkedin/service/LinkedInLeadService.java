package com.myproject.linkedin.service;

import com.myproject.linkedin.model.LinkedInLead;
import com.myproject.linkedin.repository.LinkedInLeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for LinkedIn Lead business logic
 * Handles lead operations and data processing
 */
@Service
public class LinkedInLeadService {

    @Autowired
    private LinkedInLeadRepository leadRepository;

    /**
     * Retrieves all leads from the database
     */
    public List<LinkedInLead> getAllLeads() {
        return leadRepository.findAll();
    }

    /**
     * Retrieves a lead by its ID
     */
    public LinkedInLead getLeadById(Long id) {
        Optional<LinkedInLead> lead = leadRepository.findById(id);
        return lead.orElse(null);
    }

    /**
     * Creates a new lead
     */
    public LinkedInLead createLead(LinkedInLead lead) {
        return leadRepository.save(lead);
    }

    /**
     * Updates an existing lead
     */
    public LinkedInLead updateLead(LinkedInLead lead) {
        if (leadRepository.existsById(lead.getId())) {
            return leadRepository.save(lead);
        }
        return null;
    }

    /**
     * Deletes a lead by ID
     */
    public boolean deleteLead(Long id) {
        if (leadRepository.existsById(id)) {
            leadRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Searches leads by multiple criteria
     */
    public List<LinkedInLead> searchLeads(String company, String location, String industry, String status) {
        return leadRepository.searchLeads(company, location, industry, status);
    }

    /**
     * Finds leads by company name
     */
    public List<LinkedInLead> findByCompany(String company) {
        return leadRepository.findByCompanyContainingIgnoreCase(company);
    }

    /**
     * Finds leads by location
     */
    public List<LinkedInLead> findByLocation(String location) {
        return leadRepository.findByLocationContainingIgnoreCase(location);
    }

    /**
     * Finds leads by industry
     */
    public List<LinkedInLead> findByIndustry(String industry) {
        return leadRepository.findByIndustryContainingIgnoreCase(industry);
    }

    /**
     * Finds leads by status
     */
    public List<LinkedInLead> findByStatus(String status) {
        return leadRepository.findByStatusContainingIgnoreCase(status);
    }

    /**
     * Finds leads by lead score range
     */
    public List<LinkedInLead> findByLeadScoreRange(Integer minScore, Integer maxScore) {
        return leadRepository.findByLeadScoreBetween(minScore, maxScore);
    }
} 