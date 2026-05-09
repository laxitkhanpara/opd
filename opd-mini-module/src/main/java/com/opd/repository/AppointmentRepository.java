package com.opd.repository;

import com.opd.entity.Appointment;
import com.opd.entity.Appointment.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Appointment Repository
 * Data access layer for Appointment entity
 *
 * @author OPD Team
 * @version 1.0.0
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /**
     * Find appointments by patient ID
     */
    List<Appointment> findByPatientIdOrderByAppointmentDateTimeDesc(Long patientId);

    /**
     * Find appointments by status
     */
    List<Appointment> findByStatusOrderByAppointmentDateTimeDesc(AppointmentStatus status);

    /**
     * Find today's appointments
     */
    @Query("SELECT a FROM Appointment a WHERE " +
            "DATE(a.appointmentDateTime) = DATE(:date) " +
            "ORDER BY a.appointmentDateTime ASC")
    List<Appointment> findTodayAppointments(@Param("date") LocalDateTime date);

    /**
     * Find appointments between date range
     */
    @Query("SELECT a FROM Appointment a WHERE " +
            "a.appointmentDateTime BETWEEN :startDate AND :endDate " +
            "ORDER BY a.appointmentDateTime ASC")
    List<Appointment> findAppointmentsBetweenDates(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}