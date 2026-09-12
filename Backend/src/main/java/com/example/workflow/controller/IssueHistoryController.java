package com.example.workflow.controller;

import com.example.workflow.dto.IssueHistoryResponse;
import com.example.workflow.service.IssueHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/issues")
public class IssueHistoryController {
    private final IssueHistoryService issueHistoryService;

    public IssueHistoryController(IssueHistoryService issueHistoryService) {
        this.issueHistoryService = issueHistoryService;
    }
    

    // Get issue history
    @GetMapping("/{issueId}/history")
    public ResponseEntity<List<IssueHistoryResponse>> getHistory(
            @PathVariable Long issueId
    ) {
        return ResponseEntity.ok(
                issueHistoryService.getIssueHistory(issueId)
        );
    }
}
