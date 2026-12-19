package com.example.clinic.repository;

import com.example.clinic.dto.DoctorAppointmentCountDTO;
import com.example.clinic.dto.SpecialtyDoctorCountDTO;
import com.example.clinic.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Integer> {

  List<Doctor> findByFullName(String fullName);

    Doctor findByUser_Id(Integer userId);


    Doctor findByPhone( String phone);

    List<Doctor> findBySpecialty(String specialty);
  List<Doctor> findByFullNameContaining(String name);
  List<Doctor> findByIsActive(Boolean active);

    @Query("update Doctor d set d.isActive = :isActive where d.id=:id")
    @Modifying
    int updateDoctorByIsActive(@Param("isActive") Boolean isActive,@Param("id") Integer id);

    List<Doctor> findAllBySpecialtyAndIsActive(String specialty, Boolean isActive);

  @Query("""
    SELECT d FROM Doctor d
    WHERE (:fullName IS NOT NULL AND d.fullName = :fullName)
       OR (:phone IS NOT NULL AND d.phone = :phone)
    """)
  List<Doctor> searchDoctors(
          @Param("fullName") String fullName,
          @Param("phone") String phone
  );

List<Doctor> findAllByOrderByFullNameAsc();

List<Doctor> findAllByOrderByCreatedAtAsc();

@Query("SELECT new com.example.clinic.dto.SpecialtyDoctorCountDTO(d.specialty,count(d.id)) FROM Doctor d GROUP BY d.specialty")
  List<SpecialtyDoctorCountDTO> findAllCountBySpecialty();

@Query("SELECT new com.example.clinic.dto.DoctorAppointmentCountDTO(d.id,d.fullName,d.specialty,count(a.id)) from Doctor d LEFT join  Appointment a on a.doctor =d WHERE d.id = :doctorId GROUP BY d.id, d.fullName, d.specialty ")
Optional<DoctorAppointmentCountDTO> findDoctorWithAppointmentCount(@Param("doctorId")Integer doctorId);


  @Query("""
    SELECT DISTINCT d
    FROM Doctor d
    JOIN Appointment a ON a.doctor = d
    """)
  List<Doctor> findAllDoctorsWithAppointments();


  @Query("""
    SELECT d
    FROM Doctor d
    LEFT JOIN Appointment a ON a.doctor = d
    WHERE a.id IS NULL
    """)
  List<Doctor> findAllDoctorsWithoutAppointments();
  @Query("""
    SELECT d
    FROM Doctor d
    WHERE d.isActive = true
    AND NOT EXISTS (
        SELECT a.id
        FROM Appointment a
        WHERE a.doctor = d
        AND a.status = com.example.clinic.model.AppointmentStatus.SCHEDULED
        AND a.appointmentTime < :endTime
        AND a.appointmentTime >= :startTime
    )
    """)
  List<Doctor> findAvailableDoctors(
          @Param("startTime") Instant startTime,
          @Param("endTime") Instant endTime
  );




}


