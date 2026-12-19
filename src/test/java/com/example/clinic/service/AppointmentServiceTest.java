package com.example.clinic.service;

import com.example.clinic.model.Appointment;
import com.example.clinic.model.AppointmentStatus;
import com.example.clinic.model.Doctor;
import com.example.clinic.repository.AppointmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    AppointmentRepository appointmentRepository;

    @InjectMocks
    AppointmentService appointmentService;

    private Appointment newAppointment() {
        Doctor doctor = new Doctor();
        doctor.setId(1);

        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setAppointmentTime(Instant.parse("2026-12-20T07:00:00Z"));
        return appointment;
    }

    @Test
    void saveAppointment_throwsWhenDoctorAlreadyBooked() {
        Appointment appointment = newAppointment();
        when(appointmentRepository.existsByDoctor_IdAndAppointmentTimeAndStatus(
                1, appointment.getAppointmentTime(), AppointmentStatus.SCHEDULED))
                .thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> appointmentService.saveAppointment(appointment));

        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void saveAppointment_savesWhenSlotIsFree() {
        Appointment appointment = newAppointment();
        when(appointmentRepository.existsByDoctor_IdAndAppointmentTimeAndStatus(
                1, appointment.getAppointmentTime(), AppointmentStatus.SCHEDULED))
                .thenReturn(false);
        when(appointmentRepository.save(appointment)).thenReturn(appointment);

        assertSame(appointment, appointmentService.saveAppointment(appointment));
    }

    @Test
    void updateAppointment_throwsWhenNewSlotTaken() {
        Appointment existing = newAppointment();
        existing.setId(5);

        Appointment changes = newAppointment();
        changes.setAppointmentTime(Instant.parse("2026-12-20T08:00:00Z"));

        when(appointmentRepository.findById(5)).thenReturn(java.util.Optional.of(existing));
        when(appointmentRepository.existsByDoctor_IdAndAppointmentTimeAndStatusAndIdNot(
                1, changes.getAppointmentTime(), AppointmentStatus.SCHEDULED, 5))
                .thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> appointmentService.updateAppointment(5, changes));
    }
}