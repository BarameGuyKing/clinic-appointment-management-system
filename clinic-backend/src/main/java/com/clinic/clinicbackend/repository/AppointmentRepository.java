package com.clinic.clinicbackend.repository;

import com.clinic.clinicbackend.model.Appointment;
import com.clinic.clinicbackend.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    List<Appointment> findByDoctorIdAndAppointmentDate(Integer doctorId, LocalDate appointmentDate);

    List<Appointment> findByPatientEmail(String email);
    
    List<Appointment> findByDoctor(Doctor doctor);

    long countByStatus(String status);

    @Query("SELECT a.status as name, COUNT(a) as value FROM Appointment a GROUP BY a.status")
    List<Object[]> countAppointmentsByStatus();

    boolean existsByPatientId(Integer patientId);
}
