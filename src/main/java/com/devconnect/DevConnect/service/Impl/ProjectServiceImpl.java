package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(findProject(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.getProjectsBySkill(skill).stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        findDeveloper(id);
        return projectRepository.getProjectsByDeveloperId(id).stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Project project = new Project();
        applyFullRequest(project, request);
        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, CreateProjectRequestDTO request) {
        Project project = findProject(id);
        applyFullRequest(project, request);
        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, UpdateProjectRequestDTO request) {
        Project project = findProject(id);
        if (request.getProjectTitle() != null) project.setProjectTitle(required(request.getProjectTitle(), "projectTitle"));
        if (request.getDescription() != null) project.setDescription(required(request.getDescription(), "description"));
        if (request.getOwnerId() != null) project.setOwner(findDeveloper(request.getOwnerId()));
        if (request.getGithubUrl() != null) project.setGithubUrl(request.getGithubUrl());
        if (request.getTechStackIds() != null) project.setTechStack(resolveSkills(request.getTechStackIds()));
        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    private void applyFullRequest(Project project, CreateProjectRequestDTO request) {
        project.setProjectTitle(required(request.getProjectTitle(), "projectTitle"));
        project.setDescription(required(request.getDescription(), "description"));
        if (request.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
        project.setOwner(findDeveloper(request.getOwnerId()));
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(resolveSkills(request.getTechStackIds()));
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }

    private List<Skill> resolveSkills(List<Long> ids) {
        List<Skill> skills = new ArrayList<>();
        if (ids == null) return skills;
        for (Long id : new LinkedHashSet<>(ids)) {
            if (id == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "techStackIds cannot contain null");
            skills.add(skillRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", id)));
        }
        return skills;
    }

    private String required(String value, String field) {
        if (value == null || value.isBlank() || value.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must contain 1 to 255 characters");
        }
        return value;
    }
}
