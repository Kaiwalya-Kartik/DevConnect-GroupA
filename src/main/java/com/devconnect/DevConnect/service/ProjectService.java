package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.*;
import java.util.List;

public interface ProjectService {
    List<ProjectResponseDTO> getAllProjects();
    ProjectResponseDTO getProjectById(Long id);
    List<ProjectResponseDTO> getProjectsBySkill(String skill);
    List<ProjectResponseDTO> getProjectsByDeveloperId(Long id);
    ProjectResponseDTO createProject(CreateProjectRequestDTO request);
    ProjectResponseDTO replaceProject(Long id, CreateProjectRequestDTO request);
    ProjectResponseDTO updateProject(Long id, UpdateProjectRequestDTO request);
}
