package com.skillsync.skillsync_backend.repository;

import com.skillsync.skillsync_backend.entity.CareerRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CareerRoleRepository
        extends JpaRepository<CareerRole, Long> {

    Optional<CareerRole> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}