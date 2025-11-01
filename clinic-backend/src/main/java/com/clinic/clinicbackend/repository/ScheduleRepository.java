package com.clinic.clinicbackend.repository;

import com.clinic.clinicbackend.model.Doctor;
import com.clinic.clinicbackend.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Integer> {
    Optional<Schedule> findByDoctorIdAndDate(Integer doctorId, LocalDate date);
    List<Schedule> findByDoctor(Doctor doctor);
}
