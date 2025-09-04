package com.myproject.linkedin.service;

import com.myproject.linkedin.model.LinkedInProfile;
import com.myproject.linkedin.repository.LinkedInProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for LinkedIn Profile business logic
 * Handles profile operations and data processing
 */
@Service
public class LinkedInProfileService {

    @Autowired
    private LinkedInProfileRepository profileRepository;

    /**
     * Retrieves all profiles from the database
     */
    public List<LinkedInProfile> getAllProfiles() {
        return profileRepository.findAll();
    }

    /**
     * Retrieves a profile by its ID
     */
    public LinkedInProfile getProfileById(Long id) {
        Optional<LinkedInProfile> profile = profileRepository.findById(id);
        return profile.orElse(null);
    }

    /**
     * Creates a new profile
     */
    public LinkedInProfile createProfile(LinkedInProfile profile) {
        return profileRepository.save(profile);
    }

    /**
     * Updates an existing profile
     */
    public LinkedInProfile updateProfile(LinkedInProfile profile) {
        if (profileRepository.existsById(profile.getId())) {
            return profileRepository.save(profile);
        }
        return null;
    }

    /**
     * Deletes a profile by ID
     */
    public boolean deleteProfile(Long id) {
        if (profileRepository.existsById(id)) {
            profileRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Searches profiles by multiple criteria
     */
    public List<LinkedInProfile> searchProfiles(String company, String location, String industry) {
        return profileRepository.searchProfiles(company, location, industry);
    }

    /**
     * Finds profiles by company name
     */
    public List<LinkedInProfile> findByCompany(String company) {
        return profileRepository.findByCompanyContainingIgnoreCase(company);
    }

    /**
     * Finds profiles by location
     */
    public List<LinkedInProfile> findByLocation(String location) {
        return profileRepository.findByLocationContainingIgnoreCase(location);
    }

    /**
     * Finds profiles by industry
     */
    public List<LinkedInProfile> findByIndustry(String industry) {
        return profileRepository.findByIndustryContainingIgnoreCase(industry);
    }
} 