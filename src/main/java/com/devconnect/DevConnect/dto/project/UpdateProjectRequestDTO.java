package com.devconnect.DevConnect.dto.project;

import java.util.List;

public class UpdateProjectRequestDTO {
    private String projectTitle;
    private String description;
    private Long ownerId;
    @jakarta.validation.constraints.Size(max = 255)
    private String githubUrl;
    private List<Long> techStackIds;

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public List<Long> getTechStackIds() { return techStackIds; }
    public void setTechStackIds(List<Long> techStackIds) { this.techStackIds = techStackIds; }
}
