package com.example.workflow.service;

import com.example.workflow.dto.ProjectRequest;
import com.example.workflow.dto.ProjectResponse;
import com.example.workflow.entity.Project;
import com.example.workflow.entity.User;
import com.example.workflow.exception.ForbiddenException;
import com.example.workflow.exception.ResourceNotFoundException;
import com.example.workflow.repository.CommentRepository;
import com.example.workflow.repository.IssueHistoryRepository;
import com.example.workflow.repository.IssueRepository;
import com.example.workflow.repository.ProjectRepository;
import com.example.workflow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final IssueRepository issueRepository;
    private final ProjectAuthorizationService projectAuthorizationService;
    private final CommentRepository commentRepository;
    private final IssueHistoryRepository issueHistoryRepository;

    public ProjectService(
            ProjectRepository projectRepository,
            UserRepository userRepository,
            IssueRepository issueRepository,
            ProjectAuthorizationService projectAuthorizationService,
            CommentRepository commentRepository,
            IssueHistoryRepository issueHistoryRepository
    ) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.issueRepository = issueRepository;
        this.projectAuthorizationService = projectAuthorizationService;
        this.commentRepository = commentRepository;
        this.issueHistoryRepository = issueHistoryRepository;
    }

    // Create project
    public ProjectResponse createProject(ProjectRequest request, Long ownerId) {

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Owner not found")
                );

        if (!owner.isActive()) {
            throw new ForbiddenException(
                    "Inactive users cannot own projects"
            );
        }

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

        projectAuthorizationService.validateCanUpdateProject(
                project,
                user
        );

        // ADMIN can update any project

        project.setName(request.getName());
        project.setDescription(request.getDescription());

        Project updatedProject = projectRepository.save(project);

        return toResponse(updatedProject);
    }

    // Delete project by Id
    @Transactional
public void deleteProject(Long id, Long userId) {

    Project project = projectRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Project not found")
            );

    User user = userRepository.findById(userId)
            .orElseThrow(() ->
                    new ResourceNotFoundException("User not found")
            );

    // Authorization
    projectAuthorizationService.validateCanDeleteProject(
            project,
            user
    );

    // Get all issues belonging to the project
    List<com.example.workflow.entity.Issue> issues =
            issueRepository.findByProjectId(id);

    // Delete related comments and history first
    for (com.example.workflow.entity.Issue issue : issues) {

        commentRepository.deleteByIssueId(issue.getId());

        issueHistoryRepository.deleteByIssueId(issue.getId());
    }

    // Delete issues
    issueRepository.deleteAll(issues);

    // Finally delete project
    projectRepository.delete(project);
}

    @Transactional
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
        projectAuthorizationService.validateCanTransferOwnership(
                project,
                currentUser
        );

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
                project.getOwner().getName(),
                issueRepository.countByProjectId(project.getId())
        );
    }

}
