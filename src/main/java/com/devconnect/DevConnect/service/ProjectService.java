package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Project;

import java.util.List;

public interface ProjectService {

    List<Project> getAllProjects();

    List<Project> getProjectsByDeveloperId(Long developerId);

    Project createProject(Project newProject);

    Project replaceProject(Long projectId, Project newProject);

    Project updateProject(Long projectId, Project partialProject);

    boolean deleteProject(Long projectId);
}
