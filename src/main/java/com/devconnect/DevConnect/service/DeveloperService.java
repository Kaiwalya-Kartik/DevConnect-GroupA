package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.*;
import java.util.List;

public interface DeveloperService {
    List<DeveloperResponseDTO> getAllDevelopers();
    DeveloperResponseDTO getDeveloperById(Long id);
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);
    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request);
    DeveloperResponseDTO replaceDeveloper(Long id, CreateDeveloperRequestDTO request);
    DeveloperResponseDTO updateDeveloper(Long id, UpdateDeveloperRequestDTO request);
}
