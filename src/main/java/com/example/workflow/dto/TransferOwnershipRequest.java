package com.example.workflow.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransferOwnershipRequest {

    @NotNull(message = "New owner ID is required")
    private Long newOwnerId;
}
