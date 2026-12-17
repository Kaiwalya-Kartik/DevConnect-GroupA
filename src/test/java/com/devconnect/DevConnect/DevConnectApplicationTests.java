package com.devconnect.DevConnect;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DevConnectApplicationTests {
    @Autowired DeveloperService developers;
    @Autowired ProjectService projects;
    @Autowired SkillRepository skills;
    @Autowired EntityManager entityManager;

    @Test
    void contextLoads() {}

    @Test
    void developerAndProjectOperationsUseDatabaseRelationships() {
        Long javaId = skills.saveAndFlush(new Skill("Java", "Programming")).getId();
        Long pythonId = skills.saveAndFlush(new Skill("Python", "Programming")).getId();
        CreateDeveloperRequestDTO request = developer("Alice", "alice@example.com", "+919876543210", javaId);
        DeveloperResponseDTO alice = developers.createDeveloper(request);
        Long aliceId = alice.getId();
        Long bobId = developers.createDeveloper(developer("Bob", "bob@example.com", "+919876543211", pythonId)).getId();
        entityManager.clear();
        alice = developers.getDeveloperById(aliceId);
        assertEquals("Alice", alice.getName());
        assertEquals(2, developers.getAllDevelopers().size());
        assertEquals(1, developers.getDevelopersBySkill("java").size());
        assertTrue(developers.getDevelopersBySkill("unknown").isEmpty());

        request.setBio("Full replacement");
        request.setSkillIds(List.of(pythonId, pythonId));
        DeveloperResponseDTO replaced = developers.replaceDeveloper(aliceId, request);
        assertEquals(aliceId, replaced.getId());
        assertEquals(List.of(pythonId), replaced.getSkillIds());
        assertEquals(alice.getCreatedAt(), replaced.getCreatedAt());
        UpdateDeveloperRequestDTO patch = new UpdateDeveloperRequestDTO();
        patch.setName("Alice Updated");
        patch.setBio(null);
        developers.updateDeveloper(aliceId, patch);
        entityManager.clear();
        DeveloperResponseDTO updated = developers.getDeveloperById(aliceId);
        assertEquals("Alice Updated", updated.getName());
        assertEquals("Full replacement", updated.getBio());
        assertEquals("alice@example.com", updated.getEmail());
        assertEquals(List.of(pythonId), updated.getSkillIds());
        assertTrue(developers.getDevelopersBySkill("java").isEmpty());

        CreateProjectRequestDTO projectRequest = new CreateProjectRequestDTO();
        projectRequest.setProjectTitle("DevConnect");
        projectRequest.setDescription("Original description");
        projectRequest.setOwnerId(aliceId);
        projectRequest.setTechStackIds(List.of(javaId));
        ProjectResponseDTO created = projects.createProject(projectRequest);
        Long projectId = created.getId();
        entityManager.clear();
        created = projects.getProjectById(projectId);
        assertEquals(aliceId, created.getOwnerId());
        assertEquals(1, projects.getAllProjects().size());
        assertEquals(1, projects.getProjectsBySkill("JAVA").size());
        assertTrue(projects.getProjectsBySkill("unknown").isEmpty());
        assertEquals(1, projects.getProjectsByDeveloperId(aliceId).size());
        assertTrue(projects.getProjectsByDeveloperId(bobId).isEmpty());

        // Existing membership model is also used by the lookup (no membership endpoint required).
        entityManager.persist(new ProjectMember(entityManager.find(Developer.class, bobId),
                entityManager.find(Project.class, projectId), ProjectMemberRole.CONTRIBUTOR));
        entityManager.flush();
        entityManager.clear();
        assertEquals(1, projects.getProjectsByDeveloperId(bobId).size());

        projectRequest.setDescription("Replacement description");
        projectRequest.setTechStackIds(List.of(pythonId));
        ProjectResponseDTO projectReplaced = projects.replaceProject(projectId, projectRequest);
        assertEquals(projectId, projectReplaced.getId());
        assertEquals(created.getCreatedAt(), projectReplaced.getCreatedAt());
        assertEquals(List.of(pythonId), projectReplaced.getTechStackIds());
        UpdateProjectRequestDTO projectPatch = new UpdateProjectRequestDTO();
        projectPatch.setProjectTitle("Updated Project");
        projectPatch.setDescription(null);
        projects.updateProject(projectId, projectPatch);
        entityManager.clear();
        ProjectResponseDTO result = projects.getProjectById(projectId);
        assertEquals("Updated Project", result.getProjectTitle());
        assertEquals("Replacement description", result.getDescription());
        assertEquals(aliceId, result.getOwnerId());
        assertEquals(List.of(pythonId), result.getTechStackIds());
        assertTrue(projects.getProjectsBySkill("java").isEmpty());
        assertEquals(1, projects.getProjectsBySkill("python").size());
        assertEquals(1, projects.getProjectsByDeveloperId(bobId).size());
        assertEquals(1, developers.getDeveloperById(aliceId).getActiveProjectCount());
    }

    private CreateDeveloperRequestDTO developer(String name, String email, String phone, Long skillId) {
        CreateDeveloperRequestDTO dto = new CreateDeveloperRequestDTO();
        dto.setName(name);
        dto.setEmail(email);
        dto.setPhoneNumber(phone);
        dto.setBio("Developer profile");
        dto.setYearsOfExperience(2.0);
        dto.setSkillIds(List.of(skillId));
        return dto;
    }
}
