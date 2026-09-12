package com.example.workflow.service;

import com.example.workflow.exception.ForbiddenException;
import com.example.workflow.entity.Comment;
import com.example.workflow.entity.Issue;
import com.example.workflow.entity.User;
import com.example.workflow.exception.ResourceNotFoundException;
import com.example.workflow.repository.CommentRepository;
import com.example.workflow.repository.IssueRepository;
import com.example.workflow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final IssueRepository issueRepository;
    private final UserRepository userRepository;

    public CommentService(
            CommentRepository commentRepository,
            IssueRepository issueRepository,
            UserRepository userRepository
    ) {
        this.commentRepository = commentRepository;
        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
    }

    // Create comment
    @Transactional
    public Comment createComment(
            Long issueId,
            Long userId,
            String content
    ) {

        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Issue not found")
                );

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        Comment comment = new Comment();

        comment.setContent(content);
        comment.setIssue(issue);
        comment.setAuthor(user);
        comment.setCreatedAt(LocalDateTime.now());

        return commentRepository.save(comment);
    }

    // Get comments for an issue
    public List<Comment> getCommentsByIssue(Long issueId) {

        issueRepository.findById(issueId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Issue not found")
                );

        return commentRepository
                .findByIssueIdOrderByCreatedAtAsc(issueId);
    }

    // Update comment
    public Comment updateComment(
            Long commentId,
            Long userId,
            String content
    ) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Comment not found")
                );

        // Only the author can update the comment
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException(
                    "You are not allowed to update this comment"
            );
        }

        comment.setContent(content);
        comment.setUpdatedAt(LocalDateTime.now());

        return commentRepository.save(comment);
    }

    // Delete comment
    public void deleteComment(Long commentId, Long userId) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Comment not found")
                );

        // Only the author can delete the comment
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException(
                    "You are not allowed to update this comment"
            );
        }

        commentRepository.delete(comment);
    }
}
