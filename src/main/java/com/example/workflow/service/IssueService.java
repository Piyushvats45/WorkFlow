package com.example.workflow.service;

import com.example.workflow.dto.IssueRequest;
import com.example.workflow.dto.IssueResponse;
import com.example.workflow.entity.*;
import com.example.workflow.exception.ForbiddenException;
import com.example.workflow.exception.ResourceNotFoundException;
import com.example.workflow.repository.IssueHistoryRepository;
import com.example.workflow.repository.IssueRepository;
import com.example.workflow.repository.ProjectRepository;
import com.example.workflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class IssueService {
    private final IssueHistoryRepository issueHistoryRepository;
    private final IssueRepository issueRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public IssueService(
            IssueRepository issueRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            IssueHistoryRepository issueHistoryRepository
    ) {
        this.issueRepository = issueRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.issueHistoryRepository = issueHistoryRepository;
    }

    // Create Issue
    public IssueResponse createIssue(IssueRequest request, Long reporterId) {

        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found")
                );

        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Reporter not found")
                );

        User assignee = null;

        if (request.getAssigneeId() != null) {
            assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Assignee not found")
                    );

            if (!assignee.isActive()) {
                throw new ForbiddenException(
                        "Cannot assign issue to an inactive user"
                );
            }
        }

        Issue issue = new Issue();

        issue.setTitle(request.getTitle());
        issue.setDescription(request.getDescription());
        issue.setStatus(request.getStatus());
        issue.setPriority(request.getPriority());
        issue.setProject(project);
        issue.setReporter(reporter);
        issue.setAssignee(assignee);

//        Issue savedIssue = issueRepository.save(issue);
//
//        return toResponse(savedIssue);
        Issue savedIssue = issueRepository.save(issue);

        IssueHistory history = new IssueHistory();

        history.setIssue(savedIssue);
        history.setUser(reporter);
        history.setAction("CREATED");
        history.setOldValue(null);
        history.setNewValue(null);
        history.setCreatedAt(LocalDateTime.now());

        issueHistoryRepository.save(history);

        return toResponse(savedIssue);
    }

    // Get all Issues
    public List<IssueResponse> getAllIssues() {

        return issueRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get Issue by ID
    public IssueResponse getIssueById(Long id) {

        Issue issue = issueRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Issue not found")
                );

        return toResponse(issue);
    }

    // Get Issues by Project
    public List<IssueResponse> getIssuesByProject(Long projectId) {

        projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found")
                );

        return issueRepository.findByProjectId(projectId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get Issues assigned to a User
    public List<IssueResponse> getIssuesByAssignee(Long userId) {

        userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        return issueRepository.findByAssigneeId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    //Update issue
    public IssueResponse updateIssue(
            Long id,
            IssueRequest request,
            Long userId
    ) {

        Issue issue = issueRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Issue not found")
                );

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        // =========================
        // AUTHORIZATION
        // =========================

        // Manager can update only issues
        // belonging to projects they own
        if (user.getRole() == Role.MANAGER
                && !issue.getProject().getOwner().getId().equals(userId)) {

            throw new ForbiddenException(
                    "You can only update issues in projects you own"
            );
        }

        // Developer can update only issues assigned to them
        if (user.getRole() == Role.DEVELOPER) {

            if (issue.getAssignee() == null
                    || !issue.getAssignee().getId().equals(userId)) {

                throw new ForbiddenException(
                        "Developers can only update issues assigned to them"
                );
            }
        }

        // Developer cannot reassign an issue
        if (user.getRole() == Role.DEVELOPER) {

            Long currentAssigneeId = issue.getAssignee() != null
                    ? issue.getAssignee().getId()
                    : null;

            Long requestedAssigneeId = request.getAssigneeId();

            if (!java.util.Objects.equals(
                    currentAssigneeId,
                    requestedAssigneeId
            )) {

                throw new ForbiddenException(
                        "Developers are not allowed to reassign issues"
                );
            }
        }

        // Developer cannot move issue between projects
        if (user.getRole() == Role.DEVELOPER
                && !issue.getProject().getId().equals(request.getProjectId())) {

            throw new ForbiddenException(
                    "Developers are not allowed to move issues between projects"
            );
        }

        // =========================
        // FETCH PROJECT
        // =========================

        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found")
                );

        if (user.getRole() == Role.MANAGER
                && !project.getOwner().getId().equals(userId)) {

            throw new ForbiddenException(
                    "You can only move issues to projects you own"
            );
        }
        // =========================
        // FETCH ASSIGNEE
        // =========================

        User assignee = null;

        if (request.getAssigneeId() != null) {

            assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Assignee not found")
                    );

            // Cannot assign to inactive user
            if (!assignee.isActive()) {

                throw new ForbiddenException(
                        "Cannot assign issue to an inactive user"
                );
            }
        }

        // =========================
        // STORE OLD VALUES
        // =========================

        String oldTitle = issue.getTitle();

        String oldStatus = issue.getStatus().name();

        String oldPriority = issue.getPriority().name();

        String oldDescription = issue.getDescription();

        String oldProject = issue.getProject().getName();

        String oldAssignee = issue.getAssignee() != null
                ? issue.getAssignee().getName()
                : null;

        // =========================
        // NEW VALUES
        // =========================

        String newTitle = request.getTitle();

        String newStatus = request.getStatus().name();

        String newPriority = request.getPriority().name();

        String newAssignee = assignee != null
                ? assignee.getName()
                : null;

        // =========================
        // UPDATE ISSUE
        // =========================

        issue.setTitle(request.getTitle());

        issue.setDescription(request.getDescription());

        issue.setStatus(request.getStatus());

        issue.setPriority(request.getPriority());

        issue.setProject(project);

        // Reporter must NOT change during update
        // issue.setReporter(reporter);

        issue.setAssignee(assignee);

        Issue updatedIssue = issueRepository.save(issue);

        // =========================
        // SAVE HISTORY
        // =========================

        String newProject = project.getName();

        if (!java.util.Objects.equals(oldProject, newProject)) {
            saveHistory(
                    updatedIssue,
                    user,
                    "PROJECT_CHANGED",
                    oldProject,
                    newProject
            );
        }

        // Description changed
        if (!java.util.Objects.equals(
                oldDescription,
                request.getDescription()
        )) {
            saveHistory(
                    updatedIssue,
                    user,
                    "DESCRIPTION_CHANGED",
                    oldDescription,
                    request.getDescription()
            );
        }

        // Title changed
        if (!java.util.Objects.equals(oldTitle, newTitle)) {

            saveHistory(
                    updatedIssue,
                    user,
                    "TITLE_CHANGED",
                    oldTitle,
                    newTitle
            );
        }

        // Status changed
        if (!oldStatus.equals(newStatus)) {

            saveHistory(
                    updatedIssue,
                    user,
                    "STATUS_CHANGED",
                    oldStatus,
                    newStatus
            );
        }

        // Priority changed
        if (!oldPriority.equals(newPriority)) {

            saveHistory(
                    updatedIssue,
                    user,
                    "PRIORITY_CHANGED",
                    oldPriority,
                    newPriority
            );
        }

        // Assignee changed
        if (!java.util.Objects.equals(oldAssignee, newAssignee)) {

            saveHistory(
                    updatedIssue,
                    user,
                    "ASSIGNEE_CHANGED",
                    oldAssignee,
                    newAssignee
            );
        }

        return toResponse(updatedIssue);
    }

    // Delete
    public void deleteIssue(Long id, Long userId) {

        Issue issue = issueRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Issue not found")
                );

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        if (user.getRole() == Role.DEVELOPER) {
            throw new ForbiddenException(
                    "Developers are not allowed to delete issues"
            );
        }

        if (user.getRole() == Role.MANAGER
                && !issue.getProject().getOwner().getId().equals(userId)) {

            throw new ForbiddenException(
                    "You can only delete issues in projects you own"
            );
        }

        issueRepository.delete(issue);
    }

    // Convert Entity → DTO
    private IssueResponse toResponse(Issue issue) {

        Long assigneeId = null;
        String assigneeName = null;

        if (issue.getAssignee() != null) {
            assigneeId = issue.getAssignee().getId();
            assigneeName = issue.getAssignee().getName();
        }

        return new IssueResponse(
                issue.getId(),
                issue.getTitle(),
                issue.getDescription(),
                issue.getStatus(),
                issue.getPriority(),
                issue.getProject().getId(),
                issue.getProject().getName(),
                issue.getReporter().getId(),
                issue.getReporter().getName(),
                assigneeId,
                assigneeName
        );
    }

    private void saveHistory(
            Issue issue,
            User user,
            String action,
            String oldValue,
            String newValue
    ) {

        IssueHistory history = new IssueHistory();

        history.setIssue(issue);
        history.setUser(user);
        history.setAction(action);
        history.setOldValue(oldValue);
        history.setNewValue(newValue);
        history.setCreatedAt(java.time.LocalDateTime.now());

        issueHistoryRepository.save(history);
    }
}
