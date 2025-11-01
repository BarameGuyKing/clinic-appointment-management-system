package com.clinic.clinicbackend.repository;

import com.clinic.clinicbackend.model.Role;
import com.clinic.clinicbackend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);

    long countByRoleAndActive(Role role, boolean active);

    long countByRoleAndRegisteredDateAfter(Role role, LocalDate date);
}