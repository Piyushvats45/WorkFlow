package com.example.workflow.service;

import com.example.workflow.entity.Role;
import com.example.workflow.entity.User;
import com.example.workflow.exception.ForbiddenException;
import org.springframework.stereotype.Service;

@Service
public class UserAuthorizationService {
    public void validateAdmin(User user) {
        if (user.getRole() != Role.ADMIN) {
            throw new ForbiddenException(
                    "Only admins are allowed to perform this operation"
            );
        }
    }
}
