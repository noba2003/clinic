package com.example.clinic.dto;

public record DoctorAppointmentCountDTO(  Integer doctorId,
                                          String fullName,
                                          String specialty,
                                          Long totalAppointments) {
}
