package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.dto.CareerRoleSkillResponse;
import com.skillsync.skillsync_backend.entity.CareerRole;
import com.skillsync.skillsync_backend.entity.CareerRoleSkill;
import com.skillsync.skillsync_backend.entity.Skill;
import com.skillsync.skillsync_backend.entity.SkillPriority;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.repository.CareerRoleRepository;
import com.skillsync.skillsync_backend.repository.CareerRoleSkillRepository;
import com.skillsync.skillsync_backend.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CareerRoleSkillService {

    private final CareerRoleRepository careerRoleRepository;
    private final CareerRoleSkillRepository careerRoleSkillRepository;
    private final SkillRepository skillRepository;

    public CareerRoleSkillService(
            CareerRoleRepository careerRoleRepository,
            CareerRoleSkillRepository careerRoleSkillRepository,
            SkillRepository skillRepository) {

        this.careerRoleRepository = careerRoleRepository;
        this.careerRoleSkillRepository = careerRoleSkillRepository;
        this.skillRepository = skillRepository;
    }

    public CareerRoleSkillResponse addSkillToCareerRole(
            Long careerRoleId,
            Long skillId,
            SkillPriority priority) {

        validateCareerRoleId(careerRoleId);
        validateSkillId(skillId);

        if (priority == null) {
            throw new BadRequestException(
                    "Skill priority is required");
        }

        CareerRole careerRole =
                careerRoleRepository.findById(careerRoleId)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Career role not found"));

        Skill skill =
                skillRepository.findById(skillId)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Skill not found"));

        if (careerRoleSkillRepository
                .existsByCareerRole_IdAndSkill_Id(
                        careerRoleId,
                        skillId)) {

            throw new BadRequestException(
                    "Skill is already assigned to this career role");
        }

        CareerRoleSkill careerRoleSkill =
                new CareerRoleSkill();

        careerRoleSkill.setCareerRole(careerRole);
        careerRoleSkill.setSkill(skill);
        careerRoleSkill.setPriority(priority);

        CareerRoleSkill saved =
                careerRoleSkillRepository.save(careerRoleSkill);

        return mapToResponse(saved);
    }

    public List<CareerRoleSkillResponse> getRequiredSkills(
            Long careerRoleId) {

        validateCareerRoleId(careerRoleId);

        if (!careerRoleRepository.existsById(careerRoleId)) {
            throw new BadRequestException(
                    "Career role not found");
        }

        return careerRoleSkillRepository
                .findByCareerRole_Id(careerRoleId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private CareerRoleSkillResponse mapToResponse(
            CareerRoleSkill careerRoleSkill) {

        return new CareerRoleSkillResponse(
                careerRoleSkill.getId(),
                careerRoleSkill.getCareerRole().getId(),
                careerRoleSkill.getCareerRole().getName(),
                careerRoleSkill.getSkill().getId(),
                careerRoleSkill.getSkill().getName(),
                careerRoleSkill.getPriority().name()
        );
    }

    private void validateCareerRoleId(Long careerRoleId) {

        if (careerRoleId == null) {
            throw new BadRequestException(
                    "Career role id is required");
        }
    }

    private void validateSkillId(Long skillId) {

        if (skillId == null) {
            throw new BadRequestException(
                    "Skill id is required");
        }
    }
}
