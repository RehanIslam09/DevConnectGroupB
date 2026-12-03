package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {

    // In Memory Storage
    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);
    private final DeveloperService developerService;

    public ProjectServiceImpl(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @Override
    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public List<Project> getProjectsByDeveloperId(Long developerId) {
        if (developerId == null || developerService.getDeveloperByID(developerId) == null) {
            return null;
        }

        List<Project> developerProjects = new ArrayList<>();
        for (Project project : projectStore.values()) {
            if (developerId.equals(project.getDeveloperId())) {
                developerProjects.add(project);
            }
        }
        return developerProjects;
    }

    @Override
    public Project createProject(Project newProject) {
        if (newProject.getDeveloperId() == null ||
                developerService.getDeveloperByID(newProject.getDeveloperId()) == null) {
            return null;
        }

        newProject.setId(idCounter.getAndIncrement());
        LocalDateTime now = LocalDateTime.now();
        if (newProject.getCreatedAt() == null) {
            newProject.setCreatedAt(now);
        }
        newProject.setUpdatedAt(now);

        projectStore.put(newProject.getId(), newProject);
        return newProject;
    }

    @Override
    public Project replaceProject(Long projectId, Project newProject) {
        if (!projectStore.containsKey(projectId)) {
            return null;
        }

        if (newProject.getDeveloperId() == null ||
                developerService.getDeveloperByID(newProject.getDeveloperId()) == null) {
            return null;
        }

        Project existingProject = projectStore.get(projectId);
        newProject.setId(projectId);
        if (newProject.getCreatedAt() == null && existingProject != null) {
            newProject.setCreatedAt(existingProject.getCreatedAt());
        }
        newProject.setUpdatedAt(LocalDateTime.now());

        projectStore.put(projectId, newProject);
        return newProject;
    }

    @Override
    public Project updateProject(Long projectId, Project partialProject) {
        Project existingProject = projectStore.get(projectId);
        if (existingProject == null) {
            return null;
        }

        if (partialProject.getDeveloperId() != null) {
            if (developerService.getDeveloperByID(partialProject.getDeveloperId()) == null) {
                return null;
            }
            existingProject.setDeveloperId(partialProject.getDeveloperId());
        }

        if (partialProject.getName() != null) {
            existingProject.setName(partialProject.getName());
        }
        if (partialProject.getDescription() != null) {
            existingProject.setDescription(partialProject.getDescription());
        }
        if (partialProject.getTechStack() != null) {
            existingProject.setTechStack(partialProject.getTechStack());
        }
        if (partialProject.getGithubUrl() != null) {
            existingProject.setGithubUrl(partialProject.getGithubUrl());
        }
        if (partialProject.getLiveUrl() != null) {
            existingProject.setLiveUrl(partialProject.getLiveUrl());
        }
        if (partialProject.getStatus() != null) {
            existingProject.setStatus(partialProject.getStatus());
        }

        existingProject.setUpdatedAt(LocalDateTime.now());
        return existingProject;
    }

    @Override
    public boolean deleteProject(Long projectId) {
        return projectStore.remove(projectId) != null;
    }
}
