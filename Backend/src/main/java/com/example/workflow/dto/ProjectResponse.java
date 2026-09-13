package com.example.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ProjectResponse {

    private Long id;
    private String name;
    private String description;

    private Long ownerId;
    private String ownerName;
    private long issueCount;
}
