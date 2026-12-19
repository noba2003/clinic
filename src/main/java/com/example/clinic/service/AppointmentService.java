package com.example.clinic.service;

import com.example.clinic.model.Appointment;
import com.example.clinic.model.AppointmentStatus;
import com.example.clinic.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;


    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public Appointment saveAppointment(Appointment appointment) {

        if (appointment == null) {
          throw new IllegalArgumentException("Appointment must not be null");
        }
        if (appointment.getDoctor() == null || appointment.getAppointmentTime() == null) {
           throw new IllegalArgumentException("Doctor and appointment time are required");
        }

        boolean taken = appointmentRepository.existsByDoctor_IdAndAppointmentTimeAndStatus(
                appointment.getDoctor().getId(),
                appointment.getAppointmentTime(),
                AppointmentStatus.SCHEDULED);

        if (taken) {
            throw new IllegalStateException("Doctor already has an appointment at this time");
        }
        return appointmentRepository.save(appointment);
    }

    public Optional<Appointment> findAppointmentById(Integer id) {

        return appointmentRepository.findById(id);
    }

    public List<Appointment> findAllAppointments() {
        return appointmentRepository.findAll();
    }

    @Transactional
    public void deleteAppointmentById(Integer id) {
        int deletedRows = appointmentRepository.deleteAppointmentById(id);
        if (deletedRows == 0) {
            throw new NoSuchElementException("Appointment not found with id: " + id);
        }
    }

    @Transactional
    public void deleteAllAppointment() {
        appointmentRepository.deleteAll();
    }

    @Transactional
    public Appointment updateAppointment(Integer id, Appointment changes) {
        if (id == null || changes == null) {
          //  throw new IllegalArgumentException("Id and appointment must not be null");
        }
        if (changes.getDoctor() == null || changes.getAppointmentTime() == null
                || changes.getStatus() == null) {
          //  throw new IllegalArgumentException("Doctor, time and status are required");
        }

        Appointment existing = appointmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found with id: " + id));

        if (changes.getStatus() == AppointmentStatus.SCHEDULED) {
            boolean taken = appointmentRepository
                    .existsByDoctor_IdAndAppointmentTimeAndStatusAndIdNot(
                            changes.getDoctor().getId(),
                            changes.getAppointmentTime(),
                            AppointmentStatus.SCHEDULED,
                            id);
            if (taken) {
             //   throw new IllegalStateException("Doctor already has an appointment at this time");
            }
        }

        existing.setPatient(changes.getPatient());
        existing.setDoctor(changes.getDoctor());
        existing.setService(changes.getService());
        existing.setAppointmentTime(changes.getAppointmentTime());
        existing.setStatus(changes.getStatus());
        existing.setNotes(changes.getNotes());

        return existing;
    }
}
