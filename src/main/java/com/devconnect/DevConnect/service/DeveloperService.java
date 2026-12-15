package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

/**
 * Service contract for the Developer module. Works only with DTOs at its boundary.
 * Throws ResourceNotFoundException (404) and DuplicateResourceException (409).
 */
public interface DeveloperService {

    /** Create a developer. Conflict (409) if email / phone / GitHub / LinkedIn already belong to someone else. */
    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO requestDTO);

    /** All developers; empty list when there are none. */
    List<DeveloperResponseDTO> getAllDevelopers();

    /** One developer by id; 404 if missing. */
    DeveloperResponseDTO getDeveloperById(Long developerId);

    /** Full update (PUT); 404 if missing, 409 on duplicates. */
    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO);

    /** Partial update (PATCH); omitted fields stay unchanged. */
    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO);

    /** Developers having the skill (case-insensitive exact name); empty list when none match. */
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);
}
