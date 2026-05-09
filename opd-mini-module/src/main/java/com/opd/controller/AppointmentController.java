package com.opd.controller;

import com.opd.dto.AppointmentDTO;
import com.opd.service.AppointmentService;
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
 * Appointment REST Controller
 * Handles all appointment-related API endpoints
 *
 * @author OPD Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class AppointmentController {

    private final AppointmentService appointmentService;

    /**
     * Create a new appointment
     * POST /api/appointments
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createAppointment(@Valid @RequestBody AppointmentDTO appointmentDTO) {
        try {
            log.info("REST request to create appointment");
            AppointmentDTO createdAppointment = appointmentService.createAppointment(appointmentDTO);
            return buildSuccessResponse("Appointment created successfully", createdAppointment, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Error creating appointment: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Get all appointments
     * GET /api/appointments
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllAppointments() {
        try {
            log.info("REST request to get all appointments");
            List<AppointmentDTO> appointments = appointmentService.getAllAppointments();
            return buildSuccessResponse("Appointments retrieved successfully", appointments, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching appointments: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get appointment by ID
     * GET /api/appointments/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getAppointmentById(@PathVariable Long id) {
        try {
            log.info("REST request to get appointment with ID: {}", id);
            AppointmentDTO appointment = appointmentService.getAppointmentById(id);
            return buildSuccessResponse("Appointment retrieved successfully", appointment, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching appointment: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Get today's appointments
     * GET /api/appointments/today
     */
    @GetMapping("/today")
    public ResponseEntity<Map<String, Object>> getTodayAppointments() {
        try {
            log.info("REST request to get today's appointments");
            List<AppointmentDTO> appointments = appointmentService.getTodayAppointments();
            return buildSuccessResponse("Today's appointments retrieved successfully", appointments, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching today's appointments: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get appointments by patient ID
     * GET /api/appointments/patient/{patientId}
     */
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<Map<String, Object>> getAppointmentsByPatientId(@PathVariable Long patientId) {
        try {
            log.info("REST request to get appointments for patient ID: {}", patientId);
            List<AppointmentDTO> appointments = appointmentService.getAppointmentsByPatientId(patientId);
            return buildSuccessResponse("Patient appointments retrieved successfully", appointments, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error fetching patient appointments: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Update appointment
     * PUT /api/appointments/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateAppointment(@PathVariable Long id,
                                                                 @Valid @RequestBody AppointmentDTO appointmentDTO) {
        try {
            log.info("REST request to update appointment with ID: {}", id);
            AppointmentDTO updatedAppointment = appointmentService.updateAppointment(id, appointmentDTO);
            return buildSuccessResponse("Appointment updated successfully", updatedAppointment, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error updating appointment: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Cancel appointment
     * PATCH /api/appointments/{id}/cancel
     */
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelAppointment(@PathVariable Long id) {
        try {
            log.info("REST request to cancel appointment with ID: {}", id);
            appointmentService.cancelAppointment(id);
            return buildSuccessResponse("Appointment cancelled successfully", null, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error cancelling appointment: {}", e.getMessage());
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Delete appointment
     * DELETE /api/appointments/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteAppointment(@PathVariable Long id) {
        try {
            log.info("REST request to delete appointment with ID: {}", id);
            appointmentService.deleteAppointment(id);
            return buildSuccessResponse("Appointment deleted successfully", null, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error deleting appointment: {}", e.getMessage());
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