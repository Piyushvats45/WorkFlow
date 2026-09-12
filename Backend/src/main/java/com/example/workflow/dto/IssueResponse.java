package com.example.workflow.dto;

import com.example.workflow.entity.IssuePriority;
import com.example.workflow.entity.IssueStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class IssueResponse {

    private Long id;
    private String title;
    private String description;

    private IssueStatus status;
    private IssuePriority priority;

    private Long projectId;
    private String projectName;

    private Long reporterId;
    private String reporterName;

    private Long assigneeId;
    private String assigneeName;
}
