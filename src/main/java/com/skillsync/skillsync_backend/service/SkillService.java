package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.entity.Skill;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import com.skillsync.skillsync_backend.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkillService {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public Skill createSkill(Skill skill) {

        if (skill == null) {
            throw new BadRequestException("Skill is required");
        }

        if (skill.getName() == null || skill.getName().trim().isEmpty()) {
            throw new BadRequestException("Skill name is required");
        }

        String name = skill.getName().trim();

        if (skillRepository.existsByNameIgnoreCase(name)) {
            throw new BadRequestException("Skill already exists");
        }

        skill.setName(name);

        if (skill.getDescription() != null) {
            skill.setDescription(skill.getDescription().trim());
        }

        return skillRepository.save(skill);
    }

    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    public Skill getSkillById(Long id) {

        return skillRepository.findById(id)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Skill not found with id: " + id));
    }

    public Skill updateSkill(Long id, Skill skillDetails) {

        if (skillDetails == null) {
            throw new BadRequestException("Skill details are required");
        }

        Skill skill = skillRepository.findById(id)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Skill not found with id: " + id));

        if (skillDetails.getName() == null ||
                skillDetails.getName().trim().isEmpty()) {

            throw new BadRequestException("Skill name is required");
        }

        String name = skillDetails.getName().trim();

        boolean nameChanged =
                !skill.getName().equalsIgnoreCase(name);

        if (nameChanged && skillRepository.existsByNameIgnoreCase(name)) {
            throw new BadRequestException("Skill already exists");
        }

        skill.setName(name);

        if (skillDetails.getDescription() != null) {
            skill.setDescription(skillDetails.getDescription().trim());
        } else {
            skill.setDescription(null);
        }

        return skillRepository.save(skill);
    }

    public void deleteSkill(Long id) {

        if (!skillRepository.existsById(id)) {
            throw new BadRequestException(
                    "Skill not found with id: " + id);
        }

        skillRepository.deleteById(id);
    }
}
