package com.example.clinic.service;

import com.example.clinic.dto.DoctorAppointmentCountDTO;
import com.example.clinic.dto.SpecialtyDoctorCountDTO;
import com.example.clinic.model.Doctor;
import com.example.clinic.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }





    public Doctor findDoctorById(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Doctor ID must not be null");

        }
        return doctorRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Doctor not found")
                );
    }
    public List<Doctor> findAll() {
        return doctorRepository.findAll();
    }

    public Doctor save(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor must not be null");

        }
        return doctorRepository.save(doctor);
    }
    public void deleteById(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Doctor ID must not be null");        }
        findDoctorById(id);
        doctorRepository.deleteById(id);
    }
    public long countDoctors() {

        return doctorRepository.count();
    }


    public List<Doctor> findByFullName(String fullname) {
        if (fullname == null || fullname.isBlank()) {
            throw new IllegalArgumentException("name Doctor must not be null or empty");
        }
       return doctorRepository.findByFullName(fullname);
    }


    public Doctor findByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("phone Doctor must not be null or empty");
        }
        Doctor doctor = doctorRepository.findByPhone(phone);
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor not found");
        }
        return doctor;
    }

    public List<Doctor> findSpecialty(String specialty) {
        if (specialty == null || specialty.isBlank()) {
            throw new IllegalArgumentException("specialty Doctor must not be null or empty");
        }
       return doctorRepository.findBySpecialty(specialty);
    }

    public  Doctor findByUserId (Integer userId) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null");

        }
        Doctor doctor = doctorRepository.findByUser_Id(userId);
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor not found");
            }

        return doctor;

    }

    public List<Doctor> findByFullNameContaining(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Doctor name must not be null or empty");
        }
        return doctorRepository.findByFullNameContaining(name);
    }

    public List<Doctor> findByIsActive(Boolean active) {
        if (active == null ) {
            throw new IllegalArgumentException("Doctor active must not be null");
        }
        return doctorRepository.findByIsActive(active);
    }
    @Transactional
        public boolean setActive(Integer id,Boolean active) {
            if (id == null) {
                throw new IllegalArgumentException("id Doctor must not be null");
            }
            if (active == null) {
                throw new IllegalArgumentException("Doctor active must not be null");
            }
        findDoctorById(id);
            int row = doctorRepository.updateDoctorByIsActive(active, id);

            return row > 0;
        }
   public List<Doctor> findAllBySpecialtyAndIsActive(String specialty, Boolean isActive){
        if (specialty == null || specialty.isBlank()) {
            throw new IllegalArgumentException("specialty Doctor must not be null or empty");
        }
        if (isActive == null) {
            throw new IllegalArgumentException("Doctor active must not be null");
        }
        return doctorRepository.findAllBySpecialtyAndIsActive(specialty, isActive);
    }

    public List<Doctor> findAllByFullNameOrPhone(String fullName, String phone){
        if ((fullName == null || fullName.isBlank())&& (phone == null || phone.isBlank())) {
            throw new IllegalArgumentException("fullName or phone Doctor must not be null or empty");
        }
        return doctorRepository.searchDoctors(
                fullName == null || fullName.isBlank() ? null : fullName,
                phone == null || phone.isBlank() ? null : phone
        );
    }
public List<Doctor> findAllByOrderByFullNameAsc(){
        return doctorRepository.findAllByOrderByFullNameAsc();
}
public List<Doctor> findAllByOrderByCreatedAtAsc(){
        return doctorRepository.findAllByOrderByCreatedAtAsc();
}
public List<SpecialtyDoctorCountDTO> findAllCountBySpecialty(){
        return doctorRepository.findAllCountBySpecialty();
}


public   List<Doctor> findAllDoctorsWithAppointments(){
        return doctorRepository.findAllDoctorsWithAppointments();
}

public   List<Doctor> findAllDoctorsWithoutAppointments(){
        return doctorRepository.findAllDoctorsWithoutAppointments();
}

    public DoctorAppointmentCountDTO findDoctorWithAppointmentCount(Integer doctorId){
        if (doctorId == null) {
            throw new IllegalArgumentException("doctorId Doctor must not be null");
        }

        return doctorRepository.findDoctorWithAppointmentCount(doctorId)
                .orElseThrow(()->
                     new IllegalArgumentException("Doctor with id " + doctorId + " not found"));
    }

    public List<Doctor> findAvailableDoctors (  Instant startTime, Instant endTime){
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("startTime or endTime must not be null");
        }

        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException(
                    "startTime must be before endTime"
            );
        }

        return doctorRepository.findAvailableDoctors(startTime, endTime);
    }
    public List<Doctor> findAvailableDoctors(LocalDate date) {

        if (date == null) {
            throw new IllegalArgumentException("date must not be null");
        }

        ZoneId zone = ZoneId.of("Asia/Kuwait");

        Instant startTime = date.atStartOfDay(zone).toInstant();

        Instant endTime = date.plusDays(1).atStartOfDay(zone).toInstant();

        return findAvailableDoctors(startTime, endTime);
    }

}
