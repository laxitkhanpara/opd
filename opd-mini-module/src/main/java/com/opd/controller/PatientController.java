package com.opd.controller;

import com.opd.dto.PatientDTO;
import com.opd.service.PatientService;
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
 * Patient REST Controller
 * Handles all patient-related API endpoints
 *
 * @author OPD Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class PatientController {

    private final PatientService patientService;

    /**
     * Create a new patient
     * POST /api/patients
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createPatient(@Valid @RequestBody PatientDTO patientDTO) {
        try {
            log.info("REST request to create patient: {}", patientDTO.getName());
            PatientDTO createdPatient = patientService.createPatient(patientDTO);
            return buildSuccessResponse("Patient created successfully", createdPatient, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Error creating patient: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get all patients
     * GET /api/patients
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllPatients() {
        try {
            log.info("REST request to get all patients");
            List<PatientDTO> patients = patientService.getAllPatients();
            return buildSuccessResponse("Patients retrieved successfully", patients, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching patients: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get patient by ID
     * GET /api/patients/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPatientById(@PathVariable Long id) {
        try {
            log.info("REST request to get patient with ID: {}", id);
            PatientDTO patient = patientService.getPatientById(id);
            return buildSuccessResponse("Patient retrieved successfully", patient, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching patient: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Search patients by name or phone
     * GET /api/patients/search?term={searchTerm}
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchPatients(@RequestParam String term) {
        try {
            log.info("REST request to search patients with term: {}", term);
            List<PatientDTO> patients = patientService.searchPatients(term);
            return buildSuccessResponse("Search completed successfully", patients, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error searching patients: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Update patient
     * PUT /api/patients/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updatePatient(@PathVariable Long id,
                                                             @Valid @RequestBody PatientDTO patientDTO) {
        try {
            log.info("REST request to update patient with ID: {}", id);
            PatientDTO updatedPatient = patientService.updatePatient(id, patientDTO);
            return buildSuccessResponse("Patient updated successfully", updatedPatient, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error updating patient: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Delete patient
     * DELETE /api/patients/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deletePatient(@PathVariable Long id) {
        try {
            log.info("REST request to delete patient with ID: {}", id);
            patientService.deletePatient(id);
            return buildSuccessResponse("Patient deleted successfully", null, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error deleting patient: {}", e.getMessage());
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