package com.example.workflow.controller;

import com.example.workflow.entity.User;
import com.example.workflow.security.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import com.example.workflow.dto.CommentRequest;
import com.example.workflow.dto.CommentResponse;
import com.example.workflow.entity.Comment;
import com.example.workflow.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    // Create comment
    @PostMapping("/issues/{issueId}/comments")
    public ResponseEntity<CommentResponse> createComment(
            @PathVariable Long issueId,
            @Valid @RequestBody CommentRequest request,
            Authentication authentication
    ) {
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();
        Comment comment = commentService.createComment(
                issueId,
                user.getId(),
                request.getContent()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(comment));
    }

    // Get all comments of an issue
    @GetMapping("/issues/{issueId}/comments")
    public ResponseEntity<List<CommentResponse>> getComments(
            @PathVariable Long issueId
    ) {
        List<Comment> comments =
                commentService.getCommentsByIssue(issueId);

        List<CommentResponse> responses = comments.stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    // Update comment
    @PutMapping("/comments/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable Long commentId,
            @Valid @RequestBody CommentRequest request,
            Authentication authentication
    ) {
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();
        Comment comment = commentService.updateComment(
                commentId,
                user.getId(),
                request.getContent()
        );

        return ResponseEntity.ok(toResponse(comment));
    }

    // Delete comment
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long commentId,
            Authentication authentication
    ) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();
        commentService.deleteComment(commentId, user.getId());

        return ResponseEntity.noContent().build();
    }

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getAuthor().getId(),
                comment.getAuthor().getName(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }
}
