package com.opd.repository;

import com.opd.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Patient Repository
 * Data access layer for Patient entity
 *
 * @author OPD Team
 * @version 1.0.0
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /**
     * Find patient by phone number
     */
    Optional<Patient> findByPhoneNumber(String phoneNumber);

    /**
     * Search patients by name or phone number
     */
    @Query("SELECT p FROM Patient p WHERE " +
            "LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "p.phoneNumber LIKE CONCAT('%', :searchTerm, '%')")
    List<Patient> searchPatients(@Param("searchTerm") String searchTerm);

    /**
     * Check if phone number exists
     */
    boolean existsByPhoneNumber(String phoneNumber);
}