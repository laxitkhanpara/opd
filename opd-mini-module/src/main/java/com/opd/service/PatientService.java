package com.opd.service;

import com.opd.dto.PatientDTO;
import com.opd.entity.Patient;
import com.opd.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Patient Service
 * Business logic for patient management
 *
 * @author OPD Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;

    /**
     * Create a new patient
     */
    public PatientDTO createPatient(PatientDTO patientDTO) {
        log.info("Creating new patient: {}", patientDTO.getName());

        // Check if phone number already exists
        if (patientRepository.existsByPhoneNumber(patientDTO.getPhoneNumber())) {
            throw new RuntimeException("Phone number already exists");
        }

        Patient patient = convertToEntity(patientDTO);
        Patient savedPatient = patientRepository.save(patient);

        log.info("Patient created successfully with ID: {}", savedPatient.getId());
        return convertToDTO(savedPatient);
    }

    /**
     * Get all patients
     */
    @Transactional(readOnly = true)
    public List<PatientDTO> getAllPatients() {
        log.info("Fetching all patients");
        return patientRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get patient by ID
     */
    @Transactional(readOnly = true)
    public PatientDTO getPatientById(Long id) {
        log.info("Fetching patient with ID: {}", id);
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with ID: " + id));
        return convertToDTO(patient);
    }

    /**
     * Search patients by name or phone
     */
    @Transactional(readOnly = true)
    public List<PatientDTO> searchPatients(String searchTerm) {
        log.info("Searching patients with term: {}", searchTerm);
        return patientRepository.searchPatients(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update patient
     */
    public PatientDTO updatePatient(Long id, PatientDTO patientDTO) {
        log.info("Updating patient with ID: {}", id);

        Patient existingPatient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with ID: " + id));

        // Check if phone number is being changed and if it already exists
        if (!existingPatient.getPhoneNumber().equals(patientDTO.getPhoneNumber()) &&
                patientRepository.existsByPhoneNumber(patientDTO.getPhoneNumber())) {
            throw new RuntimeException("Phone number already exists");
        }

        existingPatient.setName(patientDTO.getName());
        existingPatient.setGender(patientDTO.getGender());
        existingPatient.setAge(patientDTO.getAge());
        existingPatient.setPhoneNumber(patientDTO.getPhoneNumber());

        Patient updatedPatient = patientRepository.save(existingPatient);
        log.info("Patient updated successfully with ID: {}", updatedPatient.getId());

        return convertToDTO(updatedPatient);
    }

    /**
     * Delete patient
     */
    public void deletePatient(Long id) {
        log.info("Deleting patient with ID: {}", id);
        if (!patientRepository.existsById(id)) {
            throw new RuntimeException("Patient not found with ID: " + id);
        }
        patientRepository.deleteById(id);
        log.info("Patient deleted successfully with ID: {}", id);
    }

    // Utility methods for DTO-Entity conversion

    private PatientDTO convertToDTO(Patient patient) {
        PatientDTO dto = new PatientDTO();
        dto.setId(patient.getId());
        dto.setName(patient.getName());
        dto.setGender(patient.getGender());
        dto.setAge(patient.getAge());
        dto.setPhoneNumber(patient.getPhoneNumber());
        dto.setCreatedAt(patient.getCreatedAt());
        dto.setUpdatedAt(patient.getUpdatedAt());
        return dto;
    }

    private Patient convertToEntity(PatientDTO dto) {
        Patient patient = new Patient();
        patient.setName(dto.getName());
        patient.setGender(dto.getGender());
        patient.setAge(dto.getAge());
        patient.setPhoneNumber(dto.getPhoneNumber());
        return patient;
    }
}