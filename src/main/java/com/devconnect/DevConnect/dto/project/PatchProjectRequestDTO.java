package com.devconnect.DevConnect.dto.project;

import com.fasterxml.jackson.annotation.JsonAlias;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public class PatchProjectRequestDTO {
    @JsonAlias({"title", "name"})
    private String projectTitle;
    private String description;
    private Long ownerId;
    @URL
    private String githubUrl;
    private List<String> techStack;

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public List<String> getTechStack() { return techStack; }
    public void setTechStack(List<String> techStack) { this.techStack = techStack; }
}
