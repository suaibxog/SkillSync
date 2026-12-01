package com.skillsync.skillsync_backend.service;

import com.skillsync.skillsync_backend.dto.LearningResourceResponse;
import com.skillsync.skillsync_backend.exception.BadRequestException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LearningResourceService {

    public List<LearningResourceResponse> getResources(
            String skillName) {

        if (skillName == null ||
                skillName.trim().isEmpty()) {

            throw new BadRequestException(
                    "Skill name is required");
        }

        String skill = skillName.trim();

        List<LearningResourceResponse> resources =
                new ArrayList<>();

        if (skill.equalsIgnoreCase("MySQL")) {

            resources.add(
                    new LearningResourceResponse(
                            "MySQL",
                            "SQL Fundamentals",
                            "Learn databases, tables, SELECT, INSERT, UPDATE and DELETE."
                    )
            );

            resources.add(
                    new LearningResourceResponse(
                            "MySQL",
                            "SQL Joins",
                            "Learn INNER JOIN, LEFT JOIN and relationships between tables."
                    )
            );

            resources.add(
                    new LearningResourceResponse(
                            "MySQL",
                            "Database Design",
                            "Learn primary keys, foreign keys and relational database design."
                    )
            );

        } else if (skill.equalsIgnoreCase("Spring Boot")) {

            resources.add(
                    new LearningResourceResponse(
                            "Spring Boot",
                            "Spring Boot Fundamentals",
                            "Learn Spring Boot project structure, dependency injection and configuration."
                    )
            );

            resources.add(
                    new LearningResourceResponse(
                            "Spring Boot",
                            "REST APIs",
                            "Learn how to build REST controllers and APIs with Spring Boot."
                    )
            );

            resources.add(
                    new LearningResourceResponse(
                            "Spring Boot",
                            "Spring Data JPA",
                            "Learn repositories, entities and database operations using JPA."
                    )
            );

        } else if (skill.equalsIgnoreCase("React")) {

            resources.add(
                    new LearningResourceResponse(
                            "React",
                            "React Fundamentals",
                            "Learn components, JSX and rendering."
                    )
            );

            resources.add(
                    new LearningResourceResponse(
                            "React",
                            "Props and State",
                            "Learn how React components communicate and manage state."
                    )
            );

            resources.add(
                    new LearningResourceResponse(
                            "React",
                            "React Hooks",
                            "Learn useState, useEffect and commonly used React hooks."
                    )
            );

        } else {

            resources.add(
                    new LearningResourceResponse(
                            skill,
                            "Fundamentals",
                            "Start with the fundamentals and core concepts of " + skill + "."
                    )
            );

            resources.add(
                    new LearningResourceResponse(
                            skill,
                            "Practical Projects",
                            "Build small practical projects to develop hands-on experience with " + skill + "."
                    )
            );
        }

        return resources;
    }
}
