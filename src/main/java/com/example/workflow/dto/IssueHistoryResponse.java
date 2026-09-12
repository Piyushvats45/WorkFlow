package com.example.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class IssueHistoryResponse {

    private Long id;

    private Long issueId;

    private Long userId;
    private String userName;

    private String action;

    private String oldValue;
    private String newValue;

    private LocalDateTime createdAt;
}
