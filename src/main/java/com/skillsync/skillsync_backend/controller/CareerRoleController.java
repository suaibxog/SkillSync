package com.skillsync.skillsync_backend.controller;

import com.skillsync.skillsync_backend.dto.CareerRoleRequest;
import com.skillsync.skillsync_backend.dto.CareerRoleResponse;
import com.skillsync.skillsync_backend.service.CareerRoleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/career-roles")
public class CareerRoleController {

    private final CareerRoleService careerRoleService;

    public CareerRoleController(
            CareerRoleService careerRoleService) {

        this.careerRoleService = careerRoleService;
    }

    @PostMapping
    public CareerRoleResponse createCareerRole(
            @RequestBody CareerRoleRequest request) {

        return careerRoleService.createCareerRole(request);
    }
    @GetMapping
    public List<CareerRoleResponse> getAllCareerRoles() {

        return careerRoleService.getAllCareerRoles();
    }

    @GetMapping("/{careerRoleId}")
    public CareerRoleResponse getCareerRoleById(
            @PathVariable Long careerRoleId) {

        return careerRoleService.getCareerRoleById(
                careerRoleId
        );
    }
}