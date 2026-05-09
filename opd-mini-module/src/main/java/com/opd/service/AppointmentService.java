package com.opd.service;

import com.opd.dto.AppointmentDTO;
import com.opd.entity.Appointment;
import com.opd.entity.Appointment.AppointmentStatus;
import com.opd.entity.Patient;
import com.opd.repository.AppointmentRepository;
import com.opd.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Appointment Service
 * Business logic for appointment management
 *
 * @author OPD Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;

    /**
     * Create a new appointment
     */
    public AppointmentDTO createAppointment(AppointmentDTO appointmentDTO) {
        log.info("Creating new appointment for patient ID: {}", appointmentDTO.getPatientId());

        Patient patient = patientRepository.findById(appointmentDTO.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found with ID: " + appointmentDTO.getPatientId()));

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctorName(appointmentDTO.getDoctorName());
        appointment.setAppointmentDateTime(appointmentDTO.getAppointmentDateTime());
        appointment.setRemarks(appointmentDTO.getRemarks());
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        Appointment savedAppointment = appointmentRepository.save(appointment);
        log.info("Appointment created successfully with ID: {}", savedAppointment.getId());

        return convertToDTO(savedAppointment);
    }

    /**
     * Get all appointments
     */
    @Transactional(readOnly = true)
    public List<AppointmentDTO> getAllAppointments() {
        log.info("Fetching all appointments");
        return appointmentRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get appointment by ID
     */
    @Transactional(readOnly = true)
    public AppointmentDTO getAppointmentById(Long id) {
        log.info("Fetching appointment with ID: {}", id);
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with ID: " + id));
        return convertToDTO(appointment);
    }

    /**
     * Get today's appointments
     */
    @Transactional(readOnly = true)
    public List<AppointmentDTO> getTodayAppointments() {
        log.info("Fetching today's appointments");
        LocalDateTime today = LocalDateTime.now();
        return appointmentRepository.findTodayAppointments(today).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get appointments by patient ID
     */
    @Transactional(readOnly = true)
    public List<AppointmentDTO> getAppointmentsByPatientId(Long patientId) {
        log.info("Fetching appointments for patient ID: {}", patientId);
        return appointmentRepository.findByPatientIdOrderByAppointmentDateTimeDesc(patientId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update appointment
     */
    public AppointmentDTO updateAppointment(Long id, AppointmentDTO appointmentDTO) {
        log.info("Updating appointment with ID: {}", id);

        Appointment existingAppointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with ID: " + id));

        existingAppointment.setDoctorName(appointmentDTO.getDoctorName());
        existingAppointment.setAppointmentDateTime(appointmentDTO.getAppointmentDateTime());
        existingAppointment.setRemarks(appointmentDTO.getRemarks());

        if (appointmentDTO.getStatus() != null) {
            existingAppointment.setStatus(AppointmentStatus.valueOf(appointmentDTO.getStatus()));
        }

        Appointment updatedAppointment = appointmentRepository.save(existingAppointment);
        log.info("Appointment updated successfully with ID: {}", updatedAppointment.getId());

        return convertToDTO(updatedAppointment);
    }

    /**
     * Cancel appointment
     */
    public void cancelAppointment(Long id) {
        log.info("Cancelling appointment with ID: {}", id);

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with ID: " + id));

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        log.info("Appointment cancelled successfully with ID: {}", id);
    }

    /**
     * Delete appointment
     */
    public void deleteAppointment(Long id) {
        log.info("Deleting appointment with ID: {}", id);
        if (!appointmentRepository.existsById(id)) {
            throw new RuntimeException("Appointment not found with ID: " + id);
        }
        appointmentRepository.deleteById(id);
        log.info("Appointment deleted successfully with ID: {}", id);
    }

    // Utility method for DTO-Entity conversion

    private AppointmentDTO convertToDTO(Appointment appointment) {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setId(appointment.getId());
        dto.setPatientId(appointment.getPatient().getId());
        dto.setPatientName(appointment.getPatient().getName());
        dto.setDoctorName(appointment.getDoctorName());
        dto.setAppointmentDateTime(appointment.getAppointmentDateTime());
        dto.setStatus(appointment.getStatus().name());
        dto.setRemarks(appointment.getRemarks());
        dto.setCreatedAt(appointment.getCreatedAt());
        dto.setUpdatedAt(appointment.getUpdatedAt());
        return dto;
    }
}