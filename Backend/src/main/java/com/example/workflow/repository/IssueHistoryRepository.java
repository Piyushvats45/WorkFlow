package com.example.workflow.repository;

import com.example.workflow.entity.IssueHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueHistoryRepository extends JpaRepository<IssueHistory, Long> {

    List<IssueHistory> findByIssueIdOrderByCreatedAtAsc(Long issueId);

    long countByIssueId(Long issueId);
    void deleteByIssueId(Long issueId);
}
