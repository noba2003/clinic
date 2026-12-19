package com.example.clinic.repository;

import com.example.clinic.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    @Modifying
    @Query("DELETE FROM Appointment a WHERE a.id = :id")
    int deleteAppointmentById(@Param("id") Integer id);

    boolean existsByDoctor_IdAndAppointmentTimeAndStatusAndIdNot(
            Integer doctorId, Instant appointmentTime, AppointmentStatus status, Integer id);
    List<Appointment> findByPatientId(Integer patientId);

    List<Appointment> findByDoctorId(Integer doctorId);

    List<Appointment> findByPatientIdAndStatus(Integer patientId, AppointmentStatus status);

    List<Appointment> findByDoctor_IdOrderByAppointmentTimeAsc(Integer doctorId);

    List<Appointment> findByPatient_IdOrderByAppointmentTimeDesc(Integer patientId);

    List<Appointment> findByDoctor_IdAndAppointmentTimeBetween(Integer doctorId, Instant start, Instant end);

    List<Appointment> findByAppointmentTimeBetween(Instant start, Instant end);

    boolean existsByDoctor_IdAndAppointmentTimeAndStatus(
            Integer doctorId, Instant appointmentTime, AppointmentStatus status);
}