package com.example.workflow.service;

import com.example.workflow.entity.Project;
import com.example.workflow.entity.Role;
import com.example.workflow.entity.User;
import com.example.workflow.exception.ForbiddenException;
import org.springframework.stereotype.Service;

@Service
public class ProjectAuthorizationService {

    public void validateCanUpdateProject(
            Project project,
            User user
    ) {
        if (user.getRole() == Role.DEVELOPER) {
            throw new ForbiddenException(
                    "Developers are not allowed to update projects"
            );
        }

        if (user.getRole() == Role.MANAGER
                && !project.getOwner().getId().equals(user.getId())) {

            throw new ForbiddenException(
                    "You can only update projects you own"
            );
        }
    }

    public void validateCanDeleteProject(
            Project project,
            User user
    ) {
        if (user.getRole() == Role.DEVELOPER) {
            throw new ForbiddenException(
                    "Developers are not allowed to delete projects"
            );
        }

        if (user.getRole() == Role.MANAGER
                && !project.getOwner().getId().equals(user.getId())) {

            throw new ForbiddenException(
                    "You can only delete projects you own"
            );
        }
    }

    public void validateCanTransferOwnership(
            Project project,
            User user
    ) {
        if (user.getRole() == Role.DEVELOPER) {
            throw new ForbiddenException(
                    "Developers are not allowed to transfer project ownership"
            );
        }

        if (user.getRole() == Role.MANAGER
                && !project.getOwner().getId().equals(user.getId())) {

            throw new ForbiddenException(
                    "You can only transfer ownership of projects you own"
            );
        }
    }
}
