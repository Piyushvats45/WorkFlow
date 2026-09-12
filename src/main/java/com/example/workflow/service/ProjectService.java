package com.example.workflow.service;

import com.example.workflow.dto.ProjectRequest;
import com.example.workflow.dto.ProjectResponse;
import com.example.workflow.entity.Project;
import com.example.workflow.entity.Role;
import com.example.workflow.entity.User;
import com.example.workflow.exception.ConflictException;
import com.example.workflow.exception.ForbiddenException;
import com.example.workflow.exception.ResourceNotFoundException;
import com.example.workflow.repository.IssueRepository;
import com.example.workflow.repository.ProjectRepository;
import com.example.workflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final IssueRepository issueRepository;

    public ProjectService(
            ProjectRepository projectRepository,
            UserRepository userRepository,
            IssueRepository issueRepository
    ) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.issueRepository = issueRepository;
    }

    // Create project
    public ProjectResponse createProject(ProjectRequest request, Long ownerId) {

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Owner not found")
                );

        Project project = new Project();

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setOwner(owner);

        Project savedProject = projectRepository.save(project);

        return toResponse(savedProject);
    }

    // Get all projects
    public List<ProjectResponse> getAllProjects() {

        return projectRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get project by ID
    public ProjectResponse getProjectById(Long id) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found")
                );

        return toResponse(project);
    }

    // Update project by Id
    public ProjectResponse updateProject(
            Long id,
            ProjectRequest request,
            Long userId
    ) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found")
                );
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        if (user.getRole() == Role.DEVELOPER) {
            throw new ForbiddenException(
                    "Developers are not allowed to update projects"
            );
        }

        if (user.getRole() == Role.MANAGER
                && !project.getOwner().getId().equals(userId)) {

            throw new ForbiddenException(
                    "You can only update projects you own"
            );
        }

        // ADMIN can update any project

        project.setName(request.getName());
        project.setDescription(request.getDescription());

        Project updatedProject = projectRepository.save(project);

        return toResponse(updatedProject);
    }

    // Delete project by Id
    public void deleteProject(Long id, Long userId) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found")
                );

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );
        // =========================
        // AUTHORIZATION
        // =========================
        if (user.getRole() == Role.DEVELOPER) {
            throw new ForbiddenException(
                    "Developers are not allowed to delete projects"
            );
        }

        if (user.getRole() == Role.MANAGER
                && !project.getOwner().getId().equals(userId)) {

            throw new ForbiddenException(
                    "You can only delete projects you own"
            );
        }
        // =========================
        // CHECK ISSUES
        // =========================
        long issueCount = issueRepository.countByProjectId(id);

        if (issueCount > 0) {
            throw new ConflictException(
                    "Cannot delete a project that contains issues"
            );
        }
        projectRepository.delete(project);
    }

    public ProjectResponse transferOwnership(
            Long projectId,
            Long newOwnerId,
            Long currentUserId
    ) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found")
                );

        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        // Developer cannot transfer ownership
        if (currentUser.getRole() == Role.DEVELOPER) {
            throw new ForbiddenException(
                    "Developers are not allowed to transfer project ownership"
            );
        }

        // Manager can transfer only projects they own
        if (currentUser.getRole() == Role.MANAGER
                && !project.getOwner().getId().equals(currentUserId)) {

            throw new ForbiddenException(
                    "You can only transfer ownership of projects you own"
            );
        }

        User newOwner = userRepository.findById(newOwnerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("New owner not found")
                );

        // Cannot transfer to inactive user
        if (!newOwner.isActive()) {
            throw new ForbiddenException(
                    "Cannot transfer ownership to an inactive user"
            );
        }

        project.setOwner(newOwner);

        Project updatedProject = projectRepository.save(project);

        return toResponse(updatedProject);
    }
    // Convert Entity → DTO
    private ProjectResponse toResponse(Project project) {

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getOwner().getId(),
                project.getOwner().getName()
        );
    }

}
