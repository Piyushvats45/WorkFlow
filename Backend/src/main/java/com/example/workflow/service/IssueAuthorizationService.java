package com.example.workflow.service;

import com.example.workflow.entity.Issue;
import com.example.workflow.entity.Project;
import com.example.workflow.entity.Role;
import com.example.workflow.entity.User;
import com.example.workflow.exception.ForbiddenException;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class IssueAuthorizationService {

    public void validateDeveloperCanUpdate(
            Issue issue,
            Long userId,
            Long requestedAssigneeId) {

        // Developer must be assigned to the issue
        if (issue.getAssignee() == null
                || !issue.getAssignee().getId().equals(userId)) {

            throw new ForbiddenException(
                    "Developers can only update issues assigned to them");
        }

        // Developer cannot reassign the issue
        Long currentAssigneeId = issue.getAssignee().getId();

        if (!Objects.equals(
                currentAssigneeId,
                requestedAssigneeId)) {

            throw new ForbiddenException(
                    "Developers are not allowed to reassign issues");
        }
    }

    public void validateDeveloperCanMoveIssue(
            Issue issue,
            Long requestedProjectId) {
        if (!issue.getProject().getId().equals(requestedProjectId)) {
            throw new ForbiddenException(
                    "Developers are not allowed to move issues between projects");
        }
    }

    public void validateManagerCanUpdate(
            Issue issue,
            Long userId) {
        if (!issue.getProject().getOwner().getId().equals(userId)) {
            throw new ForbiddenException(
                    "You can only update issues in projects you own");
        }
    }

    public void validateManagerCanMoveIssue(
            Project targetProject,
            Long userId) {
        if (!targetProject.getOwner().getId().equals(userId)) {
            throw new ForbiddenException(
                    "You can only move issues to projects you own");
        }
    }

    public void validateCanDeleteIssue(
            Issue issue,
            User user) {
        if (user.getRole() == Role.DEVELOPER) {
            throw new ForbiddenException(
                    "Developers are not allowed to delete issues");
        }

        if (user.getRole() == Role.MANAGER
                && !issue.getProject().getOwner().getId().equals(user.getId())) {

            throw new ForbiddenException(
                    "You can only delete issues in projects you own");
        }
    }

    public void validateCanCreateIssue(
            User user,
            Project project) {
        if (user.getRole() == Role.DEVELOPER) {
            throw new ForbiddenException(
                    "Developers are not allowed to create issues");
        }

        if (user.getRole() == Role.MANAGER
                && !project.getOwner().getId().equals(user.getId())) {

            throw new ForbiddenException(
                    "Managers can only create issues in projects they own");
        }
    }
}
