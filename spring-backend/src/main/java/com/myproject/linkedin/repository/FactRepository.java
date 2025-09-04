package com.myproject.linkedin.repository;

import com.myproject.linkedin.model.Fact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Fact entity
 * Provides data access methods for facts
 */
@Repository
public interface FactRepository extends JpaRepository<Fact, Long> {
    
    /**
     * Find fact by external API ID
     */
    Optional<Fact> findByExternalId(String externalId);
    
    /**
     * Find facts by source
     */
    List<Fact> findBySource(String source);
    
    /**
     * Find facts by language
     */
    List<Fact> findByLanguage(String language);
    
    /**
     * Search facts by text content (case-insensitive)
     */
    @Query("SELECT f FROM Fact f WHERE LOWER(f.text) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Fact> searchByText(@Param("searchTerm") String searchTerm);
    
    /**
     * Find facts by validation type
     */
    List<Fact> findByValidatorType(com.myproject.linkedin.model.enums.ValidationType validatorType);
}
