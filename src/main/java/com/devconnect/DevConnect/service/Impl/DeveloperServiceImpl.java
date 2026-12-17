package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long id) {
        return DeveloperResponseDTO.from(findDeveloper(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            throw conflict();
        }
        Developer developer = new Developer();
        applyFullRequest(developer, request);
        return save(developer);
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long id, CreateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(id);
        checkDuplicates(id, request.getEmail(), request.getPhoneNumber());
        applyFullRequest(developer, request);
        developer.setUpdatedAt(LocalDateTime.now());
        return save(developer);
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long id, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(id);
        checkDuplicates(id, request.getEmail(), request.getPhoneNumber());
        // Null (including explicit JSON null) leaves the field unchanged.
        if (request.getName() != null) developer.setName(required(request.getName(), "name"));
        if (request.getEmail() != null) developer.setEmail(required(request.getEmail(), "email"));
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(required(request.getPhoneNumber(), "phoneNumber"));
        if (request.getBio() != null) developer.setBio(required(request.getBio(), "bio"));
        if (request.getGithubUrl() != null) developer.setGitHubURL(request.getGithubUrl());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getSkillIds() != null) developer.setSkills(resolveSkills(request.getSkillIds()));
        developer.setUpdatedAt(LocalDateTime.now());
        return save(developer);
    }

    private void applyFullRequest(Developer developer, CreateDeveloperRequestDTO request) {
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkillIds()));
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }

    private List<Skill> resolveSkills(List<Long> ids) {
        List<Skill> skills = new ArrayList<>();
        if (ids == null) return skills;
        for (Long id : new LinkedHashSet<>(ids)) {
            if (id == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "skillIds cannot contain null");
            skills.add(skillRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", id)));
        }
        return skills;
    }

    private void checkDuplicates(Long id, String email, String phone) {
        if ((email != null && developerRepository.existsByEmailAndDeveloperIdNot(email, id)) ||
            (phone != null && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, id))) {
            throw conflict();
        }
    }

    private DeveloperResponseDTO save(Developer developer) {
        try {
            return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer violates a database constraint", e);
        }
    }

    private ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number already exists");
    }

    private String required(String value, String field) {
        if (value.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must not be blank");
        return value;
    }
}
