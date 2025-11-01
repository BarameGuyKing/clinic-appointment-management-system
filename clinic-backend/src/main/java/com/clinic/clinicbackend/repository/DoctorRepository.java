package com.clinic.clinicbackend.repository;

import com.clinic.clinicbackend.model.Doctor;
import com.clinic.clinicbackend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Integer> {
    Optional<Doctor> findByUser(User user);
}
