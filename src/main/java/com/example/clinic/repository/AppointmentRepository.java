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

    @Modifying
    @Query("""
                UPDATE Appointment a
                SET a.patient = :patient,
                    a.doctor = :doctor,
                    a.service = :service,
                    a.appointmentTime = :appointmentTime,
                    a.status = :status,
                    a.notes = :notes,
                    a.updatedAt = CURRENT_TIMESTAMP
                WHERE a.id = :id
            """)
    int updateAppointmentById(
            @Param("id") Integer id,
            @Param("patient") Patient patient,
            @Param("doctor") Doctor doctor,
            @Param("service") Service service,
            @Param("appointmentTime") Instant appointmentTime,
            @Param("status") AppointmentStatus status,
            @Param("notes") String notes
    );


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