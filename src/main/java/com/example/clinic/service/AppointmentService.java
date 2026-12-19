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
        //    throw new IllegalArgumentException("Appointment must not be null");
        }
        if (appointment.getDoctor() == null || appointment.getAppointmentTime() == null) {
           // throw new IllegalArgumentException("Doctor and appointment time are required");
        }

        boolean taken = appointmentRepository.existsByDoctor_IdAndAppointmentTimeAndStatus(
                appointment.getDoctor().getId(),
                appointment.getAppointmentTime(),
                AppointmentStatus.SCHEDULED);

        if (taken) {
           // throw new IllegalStateException("Doctor already has an appointment at this time");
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
    public int updateAppointmentById(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment must not be null");

        }

        return appointmentRepository.updateAppointmentById(
                appointment.getId(),
                appointment.getPatient(),
                appointment.getDoctor(),
                appointment.getService(),
                appointment.getAppointmentTime(),
                appointment.getStatus(),
                appointment.getNotes()
        );
    }

}
