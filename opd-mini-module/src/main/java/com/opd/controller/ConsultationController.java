package com.opd.controller;

import com.opd.dto.ConsultationDTO;
import com.opd.service.ConsultationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Consultation REST Controller
 * Handles all consultation-related API endpoints
 *
 * @author OPD Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/consultations")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class ConsultationController {

    private final ConsultationService consultationService;

    /**
     * Create a new consultation
     * POST /api/consultations
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createConsultation(@Valid @RequestBody ConsultationDTO consultationDTO) {
        try {
            log.info("REST request to create consultation");
            ConsultationDTO createdConsultation = consultationService.createConsultation(consultationDTO);
            return buildSuccessResponse("Consultation created successfully", createdConsultation, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Error creating consultation: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get all consultations
     * GET /api/consultations
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllConsultations() {
        try {
            log.info("REST request to get all consultations");
            List<ConsultationDTO> consultations = consultationService.getAllConsultations();
            return buildSuccessResponse("Consultations retrieved successfully", consultations, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching consultations: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get consultation by ID
     * GET /api/consultations/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getConsultationById(@PathVariable Long id) {
        try {
            log.info("REST request to get consultation with ID: {}", id);
            ConsultationDTO consultation = consultationService.getConsultationById(id);
            return buildSuccessResponse("Consultation retrieved successfully", consultation, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching consultation: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Get consultation by appointment ID
     * GET /api/consultations/appointment/{appointmentId}
     */
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<Map<String, Object>> getConsultationByAppointmentId(@PathVariable Long appointmentId) {
        try {
            log.info("REST request to get consultation for appointment ID: {}", appointmentId);
            ConsultationDTO consultation = consultationService.getConsultationByAppointmentId(appointmentId);
            return buildSuccessResponse("Consultation retrieved successfully", consultation, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching consultation: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Get consultations by patient ID
     * GET /api/consultations/patient/{patientId}
     */
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<Map<String, Object>> getConsultationsByPatientId(@PathVariable Long patientId) {
        try {
            log.info("REST request to get consultations for patient ID: {}", patientId);
            List<ConsultationDTO> consultations = consultationService.getConsultationsByPatientId(patientId);
            return buildSuccessResponse("Patient consultations retrieved successfully", consultations, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching patient consultations: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Get completed consultations by patient ID
     * GET /api/consultations/patient/{patientId}/completed
     */
    @GetMapping("/patient/{patientId}/completed")
    public ResponseEntity<Map<String, Object>> getCompletedConsultationsByPatientId(@PathVariable Long patientId) {
        try {
            log.info("REST request to get completed consultations for patient ID: {}", patientId);
            List<ConsultationDTO> consultations = consultationService.getCompletedConsultationsByPatientId(patientId);
            return buildSuccessResponse("Completed consultations retrieved successfully", consultations, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching completed consultations: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Update consultation
     * PUT /api/consultations/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateConsultation(@PathVariable Long id,
                                                                  @Valid @RequestBody ConsultationDTO consultationDTO) {
        try {
            log.info("REST request to update consultation with ID: {}", id);
            ConsultationDTO updatedConsultation = consultationService.updateConsultation(id, consultationDTO);
            return buildSuccessResponse("Consultation updated successfully", updatedConsultation, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error updating consultation: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Mark consultation as complete
     * PATCH /api/consultations/{id}/complete
     */
    @PatchMapping("/{id}/complete")
    public ResponseEntity<Map<String, Object>> markConsultationComplete(@PathVariable Long id) {
        try {
            log.info("REST request to mark consultation as complete with ID: {}", id);
            ConsultationDTO consultation = consultationService.markConsultationComplete(id);
            return buildSuccessResponse("Consultation marked as complete", consultation, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error marking consultation as complete: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Delete consultation
     * DELETE /api/consultations/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteConsultation(@PathVariable Long id) {
        try {
            log.info("REST request to delete consultation with ID: {}", id);
            consultationService.deleteConsultation(id);
            return buildSuccessResponse("Consultation deleted successfully", null, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error deleting consultation: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    // Utility methods for building responses

    private ResponseEntity<Map<String, Object>> buildSuccessResponse(String message, Object data, HttpStatus status) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("data", data);
        return new ResponseEntity<>(response, status);
    }

    private ResponseEntity<Map<String, Object>> buildErrorResponse(String message, HttpStatus status) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("data", null);
        return new ResponseEntity<>(response, status);
    }
}