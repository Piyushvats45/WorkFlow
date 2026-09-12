package com.example.workflow.service;

import com.example.workflow.dto.IssueHistoryResponse;
import com.example.workflow.entity.Issue;
import com.example.workflow.entity.IssueHistory;
import com.example.workflow.entity.User;
import com.example.workflow.exception.ResourceNotFoundException;
import com.example.workflow.repository.IssueHistoryRepository;
import com.example.workflow.repository.IssueRepository;
import com.example.workflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class IssueHistoryService {

    private final IssueHistoryRepository issueHistoryRepository;
    private final IssueRepository issueRepository;
    private final UserRepository userRepository;

    public IssueHistoryService(
            IssueHistoryRepository issueHistoryRepository,
            IssueRepository issueRepository,
            UserRepository userRepository
    ) {
        this.issueHistoryRepository = issueHistoryRepository;
        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
    }

    // Add history entry
    public IssueHistoryResponse addHistory(
            Long issueId,
            Long userId,
            String action,
            String oldValue,
            String newValue
    ) {

        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Issue not found")
                );

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        IssueHistory history = new IssueHistory();

        history.setIssue(issue);
        history.setUser(user);
        history.setAction(action);
        history.setOldValue(oldValue);
        history.setNewValue(newValue);
        history.setCreatedAt(LocalDateTime.now());

        IssueHistory savedHistory =
                issueHistoryRepository.save(history);

        return toResponse(savedHistory);
    }

    // Get issue history
    public List<IssueHistoryResponse> getIssueHistory(Long issueId) {

        issueRepository.findById(issueId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Issue not found")
                );

        return issueHistoryRepository
                .findByIssueIdOrderByCreatedAtAsc(issueId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private IssueHistoryResponse toResponse(IssueHistory history) {

        return new IssueHistoryResponse(
                history.getId(),
                history.getIssue().getId(),
                history.getUser().getId(),
                history.getUser().getName(),
                history.getAction(),
                history.getOldValue(),
                history.getNewValue(),
                history.getCreatedAt()
        );
    }
}
