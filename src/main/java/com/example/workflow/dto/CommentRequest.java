package com.example.workflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentRequest {
    private Long userId;

    @NotBlank(message = "Comment content cannot be empty")
    private String content;
}
