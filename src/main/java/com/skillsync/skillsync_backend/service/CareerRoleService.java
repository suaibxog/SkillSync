package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.dto.CareerRoleRequest;
import com.skillsync.skillsync_backend.dto.CareerRoleResponse;
import com.skillsync.skillsync_backend.entity.CareerRole;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.repository.CareerRoleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CareerRoleService {

    private final CareerRoleRepository careerRoleRepository;

    public CareerRoleService(CareerRoleRepository careerRoleRepository) {
        this.careerRoleRepository = careerRoleRepository;
    }

    public CareerRoleResponse createCareerRole(CareerRoleRequest request) {

        if (request == null) {
            throw new BadRequestException("Career role request is required");
        }

        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new BadRequestException("Career role name is required");
        }

        String name = request.getName().trim();

        if (careerRoleRepository.existsByNameIgnoreCase(name)) {
            throw new BadRequestException("Career role already exists");
        }

        CareerRole careerRole = new CareerRole();
        careerRole.setName(name);

        if (request.getDescription() != null) {
            careerRole.setDescription(request.getDescription().trim());
        }

        CareerRole savedCareerRole = careerRoleRepository.save(careerRole);

        return toResponse(savedCareerRole);
    }

    public List<CareerRoleResponse> getAllCareerRoles() {
        return careerRoleRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CareerRoleResponse getCareerRoleById(Long careerRoleId) {

        CareerRole careerRole = careerRoleRepository.findById(careerRoleId)
                .orElseThrow(() ->
                        new BadRequestException("Career role not found"));

        return toResponse(careerRole);
    }

    private CareerRoleResponse toResponse(CareerRole careerRole) {
        return new CareerRoleResponse(
                careerRole.getId(),
                careerRole.getName(),
                careerRole.getDescription()
        );
    }
}
