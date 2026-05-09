package com.opd.repository;

import com.opd.entity.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Consultation Repository
 * Data access layer for Consultation entity
 *
 * @author OPD Team
 * @version 1.0.0
 */
@Repository
public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    /**
     * Find consultation by appointment ID
     */
    Optional<Consultation> findByAppointmentId(Long appointmentId);

    /**
     * Find all consultations for a patient
     */
    @Query("SELECT c FROM Consultation c " +
            "JOIN c.appointment a " +
            "WHERE a.patient.id = :patientId " +
            "ORDER BY c.createdAt DESC")
    List<Consultation> findByPatientId(@Param("patientId") Long patientId);

    /**
     * Find completed consultations for a patient
     */
    @Query("SELECT c FROM Consultation c " +
            "JOIN c.appointment a " +
            "WHERE a.patient.id = :patientId AND c.isCompleted = true " +
            "ORDER BY c.createdAt DESC")
    List<Consultation> findCompletedConsultationsByPatientId(@Param("patientId") Long patientId);

    /**
     * Check if consultation exists for appointment
     */
    boolean existsByAppointmentId(Long appointmentId);
}