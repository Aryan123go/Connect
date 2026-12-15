package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Body of PATCH /api/v1/projects/{id}  (PARTIAL update).
 *
 * Contract:
 *  - Every field is optional. An OMITTED field is left unchanged.
 *  - An explicit JSON null is treated exactly like an omitted field (unchanged),
 *    because a plain DTO cannot tell "missing" and "null" apart.
 *  - title, description and status are required on the project, so they can be changed but never cleared.
 */
public class PatchProjectRequestDTO {

    @Pattern(regexp = ".*\\S.*", message = "Title must not be blank")
    @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
    private String title;

    @Pattern(regexp = ".*\\S.*", message = "Description must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    private ProjectStatus status;

    public PatchProjectRequestDTO() {}

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }
}
