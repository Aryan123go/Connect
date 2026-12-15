package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

/**
 * Service contract for the Project module. Works only with DTOs at its boundary.
 * Throws ResourceNotFoundException (404) and DuplicateResourceException (409).
 */
public interface ProjectService {

    /** Create a project. 404 if owner missing; 409 if this owner already has a project with the same title. */
    ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO);

    /** All projects; empty list when there are none. */
    List<ProjectResponseDTO> getAllProjects();

    /** One project by id; 404 if missing. */
    ProjectResponseDTO getProjectById(Long projectId);

    /** Full update (PUT); 404 if missing, 409 on duplicate title for the same owner. */
    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO);

    /** Partial update (PATCH); omitted fields stay unchanged. */
    ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO);

    /** Projects whose owner or members have the skill (case-insensitive); empty list when none match. */
    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    /** Projects owned by or joined by the developer; 404 if the developer does not exist. */
    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);
}
