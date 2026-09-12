package com.example.workflow.dto;

import com.example.workflow.entity.IssuePriority;
import com.example.workflow.entity.IssueStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IssueRequest {

    @NotBlank(message = "Issue title cannot be empty")
    private String title;

    private String description;

    @NotNull(message = "Status is required")
    private IssueStatus status;

    @NotNull(message = "Priority is required")
    private IssuePriority priority;

    @NotNull(message = "Project ID is required")
    private Long projectId;


    private Long assigneeId;
}
