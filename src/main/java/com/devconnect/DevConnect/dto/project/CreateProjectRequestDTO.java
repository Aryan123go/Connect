package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Body of POST /api/v1/projects.
 * id, createdAt, updatedAt and the member list are server-controlled and are NOT part of this contract.
 * The owner is automatically added as a member with role OWNER.
 */
public class CreateProjectRequestDTO {

    @NotBlank(message = "Title is required and must not be blank")
    @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    /** Optional. Defaults to OPEN when omitted. */
    private ProjectStatus status;

    /** ID of an existing developer who will own the project. */
    @NotNull(message = "ownerId is required")
    private Long ownerId;

    public CreateProjectRequestDTO() {}

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
}
