package com.opd.service;

import com.opd.dto.ConsultationDTO;
import com.opd.entity.Appointment;
import com.opd.entity.Appointment.AppointmentStatus;
import com.opd.entity.Consultation;
import com.opd.repository.AppointmentRepository;
import com.opd.repository.ConsultationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Consultation Service
 * Business logic for consultation management
 *
 * @author OPD Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final AppointmentRepository appointmentRepository;

    /**
     * Create a new consultation
     */
    public ConsultationDTO createConsultation(ConsultationDTO consultationDTO) {
        log.info("Creating new consultation for appointment ID: {}", consultationDTO.getAppointmentId());

        // Check if consultation already exists for this appointment
        if (consultationRepository.existsByAppointmentId(consultationDTO.getAppointmentId())) {
            throw new RuntimeException("Consultation already exists for this appointment");
        }

        Appointment appointment = appointmentRepository.findById(consultationDTO.getAppointmentId())
                .orElseThrow(() -> new RuntimeException("Appointment not found with ID: " + consultationDTO.getAppointmentId()));

        Consultation consultation = new Consultation();
        consultation.setAppointment(appointment);
        consultation.setBloodPressure(consultationDTO.getBloodPressure());
        consultation.setHeartRate(consultationDTO.getHeartRate());
        consultation.setDoctorNotes(consultationDTO.getDoctorNotes());
        consultation.setPrescription(consultationDTO.getPrescription());
        consultation.setIsCompleted(consultationDTO.getIsCompleted() != null ? consultationDTO.getIsCompleted() : false);

        Consultation savedConsultation = consultationRepository.save(consultation);

        // Update appointment status if consultation is completed
        if (savedConsultation.getIsCompleted()) {
            appointment.setStatus(AppointmentStatus.COMPLETED);
            appointmentRepository.save(appointment);
        }

        log.info("Consultation created successfully with ID: {}", savedConsultation.getId());
        return convertToDTO(savedConsultation);
    }

    /**
     * Get all consultations
     */
    @Transactional(readOnly = true)
    public List<ConsultationDTO> getAllConsultations() {
        log.info("Fetching all consultations");
        return consultationRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get consultation by ID
     */
    @Transactional(readOnly = true)
    public ConsultationDTO getConsultationById(Long id) {
        log.info("Fetching consultation with ID: {}", id);
        Consultation consultation = consultationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consultation not found with ID: " + id));
        return convertToDTO(consultation);
    }

    /**
     * Get consultation by appointment ID
     */
    @Transactional(readOnly = true)
    public ConsultationDTO getConsultationByAppointmentId(Long appointmentId) {
        log.info("Fetching consultation for appointment ID: {}", appointmentId);
        Consultation consultation = consultationRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new RuntimeException("Consultation not found for appointment ID: " + appointmentId));
        return convertToDTO(consultation);
    }

    /**
     * Get consultations by patient ID
     */
    @Transactional(readOnly = true)
    public List<ConsultationDTO> getConsultationsByPatientId(Long patientId) {
        log.info("Fetching consultations for patient ID: {}", patientId);
        return consultationRepository.findByPatientId(patientId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get completed consultations by patient ID
     */
    @Transactional(readOnly = true)
    public List<ConsultationDTO> getCompletedConsultationsByPatientId(Long patientId) {
        log.info("Fetching completed consultations for patient ID: {}", patientId);
        return consultationRepository.findCompletedConsultationsByPatientId(patientId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update consultation
     */
    public ConsultationDTO updateConsultation(Long id, ConsultationDTO consultationDTO) {
        log.info("Updating consultation with ID: {}", id);

        Consultation existingConsultation = consultationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consultation not found with ID: " + id));

        existingConsultation.setBloodPressure(consultationDTO.getBloodPressure());
        existingConsultation.setHeartRate(consultationDTO.getHeartRate());
        existingConsultation.setDoctorNotes(consultationDTO.getDoctorNotes());
        existingConsultation.setPrescription(consultationDTO.getPrescription());
        existingConsultation.setIsCompleted(consultationDTO.getIsCompleted());

        Consultation updatedConsultation = consultationRepository.save(existingConsultation);

        // Update appointment status if consultation is marked as completed
        if (updatedConsultation.getIsCompleted()) {
            Appointment appointment = updatedConsultation.getAppointment();
            appointment.setStatus(AppointmentStatus.COMPLETED);
            appointmentRepository.save(appointment);
        }

        log.info("Consultation updated successfully with ID: {}", updatedConsultation.getId());
        return convertToDTO(updatedConsultation);
    }

    /**
     * Mark consultation as complete
     */
    public ConsultationDTO markConsultationComplete(Long id) {
        log.info("Marking consultation as complete with ID: {}", id);

        Consultation consultation = consultationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consultation not found with ID: " + id));

        consultation.setIsCompleted(true);
        Consultation updatedConsultation = consultationRepository.save(consultation);

        // Update appointment status
        Appointment appointment = consultation.getAppointment();
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        log.info("Consultation marked as complete with ID: {}", id);
        return convertToDTO(updatedConsultation);
    }

    /**
     * Delete consultation
     */
    public void deleteConsultation(Long id) {
        log.info("Deleting consultation with ID: {}", id);
        if (!consultationRepository.existsById(id)) {
            throw new RuntimeException("Consultation not found with ID: " + id);
        }
        consultationRepository.deleteById(id);
        log.info("Consultation deleted successfully with ID: {}", id);
    }

    // Utility method for DTO-Entity conversion

    private ConsultationDTO convertToDTO(Consultation consultation) {
        ConsultationDTO dto = new ConsultationDTO();
        dto.setId(consultation.getId());
        dto.setAppointmentId(consultation.getAppointment().getId());
        dto.setPatientName(consultation.getAppointment().getPatient().getName());
        dto.setDoctorName(consultation.getAppointment().getDoctorName());
        dto.setAppointmentDateTime(consultation.getAppointment().getAppointmentDateTime());
        dto.setBloodPressure(consultation.getBloodPressure());
        dto.setHeartRate(consultation.getHeartRate());
        dto.setDoctorNotes(consultation.getDoctorNotes());
        dto.setPrescription(consultation.getPrescription());
        dto.setIsCompleted(consultation.getIsCompleted());
        dto.setCreatedAt(consultation.getCreatedAt());
        dto.setUpdatedAt(consultation.getUpdatedAt());
        return dto;
    }
}