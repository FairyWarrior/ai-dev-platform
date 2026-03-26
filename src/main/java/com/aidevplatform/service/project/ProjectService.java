package com.aidevplatform.service.project;

import com.aidevplatform.dto.request.ProjectCreateRequest;
import com.aidevplatform.dto.response.ProjectResponse;
import com.aidevplatform.entity.Project;
import com.aidevplatform.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final String workspaceRoot;

    public ProjectService(ProjectRepository projectRepository,
                          @Value("${app.workspace.root:./workspaces}") String workspaceRoot) {
        this.projectRepository = projectRepository;
        this.workspaceRoot = workspaceRoot;
    }

    public List<ProjectResponse> listProjects() {
        return projectRepository.findAllByOrderByUpdatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public ProjectResponse getProject(Long id) {
        return projectRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new RuntimeException("Project not found: " + id));
    }

    public ProjectResponse createProject(ProjectCreateRequest request) {
        String safeName = request.getName().replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5_-]", "_");
        Path workspacePath = Paths.get(workspaceRoot, safeName).toAbsolutePath();

        try {
            Files.createDirectories(workspacePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create workspace directory", e);
        }

        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .workspacePath(workspacePath.toString())
                .language(request.getLanguage())
                .build();

        return toResponse(projectRepository.save(project));
    }

    public ProjectResponse updateProject(Long id, ProjectCreateRequest request) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found: " + id));
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setLanguage(request.getLanguage());
        return toResponse(projectRepository.save(project));
    }

    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }

    public String getWorkspacePath(Long projectId) {
        return projectRepository.findById(projectId)
                .map(Project::getWorkspacePath)
                .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
    }

    private ProjectResponse toResponse(Project project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .workspacePath(project.getWorkspacePath())
                .language(project.getLanguage())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }
}
