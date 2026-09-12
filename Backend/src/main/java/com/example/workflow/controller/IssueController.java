package com.example.workflow.controller;

import com.example.workflow.entity.User;
import com.example.workflow.security.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import com.example.workflow.dto.IssueRequest;
import com.example.workflow.dto.IssueResponse;
import com.example.workflow.service.IssueService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/issues")
public class IssueController {

    private final IssueService issueService;
    public IssueController(IssueService issueService){
        this.issueService = issueService;
    }

    // Create Issue
    @PostMapping
    public ResponseEntity<IssueResponse> createIssue(
            @Valid @RequestBody IssueRequest request,
            Authentication authentication
    ) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();

        return ResponseEntity.status(HttpStatus.CREATED).body(
                issueService.createIssue(request, user.getId())
        );
    }

    // Get all Issues
    @GetMapping
    public ResponseEntity<List<IssueResponse>> getAllIssues() {
        return ResponseEntity.ok(
                issueService.getAllIssues()
        );
    }

    // Get Issue by ID
    @GetMapping("/{id}")
    public ResponseEntity<IssueResponse> getIssueById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                issueService.getIssueById(id)
        );
    }

    // Get Issues by Project
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<IssueResponse>> getIssuesByProject(
            @PathVariable Long projectId
    ) {
        return ResponseEntity.ok(
                issueService.getIssuesByProject(projectId)
        );
    }

    // Get Issues assigned to User
    @GetMapping("/assignee/{userId}")
    public ResponseEntity<List<IssueResponse>> getIssuesByAssignee(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                issueService.getIssuesByAssignee(userId)
        );
    }

    // Update
    @PutMapping("/{id}")
    public ResponseEntity<IssueResponse> updateIssue(
            @PathVariable Long id,
            @Valid @RequestBody IssueRequest request,
            Authentication authentication
    ) {
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();
        return ResponseEntity.ok(
                issueService.updateIssue(id, request, user.getId())
        );
    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIssue(
            @PathVariable Long id,
            Authentication authentication
    ) {
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();

        issueService.deleteIssue(id, user.getId());

        return ResponseEntity.noContent().build();
    }
}
