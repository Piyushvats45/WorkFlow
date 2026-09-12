package com.example.workflow.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "issue_history",
        indexes = {
                @Index(name = "idx_history_issue", columnList = "issue_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IssueHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "issue_id", nullable = false)
    private Issue issue;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String action;

    private String oldValue;

    private String newValue;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
