package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
    }

    // ------------------------------------------------------------------ create

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        Developer owner = developerRepository.findById(requestDTO.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer (owner) not found with id " + requestDTO.getOwnerId()));

        ensureUniqueTitle(null, owner.getDeveloperId(), projectMapper.clean(requestDTO.getTitle()));

        Project saved = projectRepository.save(projectMapper.toEntity(requestDTO, owner));
        return projectMapper.toResponse(saved);
    }

    // -------------------------------------------------------------------- read

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectMapper.toResponseList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return projectMapper.toResponse(findProjectOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return new ArrayList<>();
        }
        return projectMapper.toResponseList(projectRepository.findProjectsBySkill(skill.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id " + developerId);
        }
        return projectMapper.toResponseList(projectRepository.findProjectsByDeveloperId(developerId));
    }

    // ------------------------------------------------------------- PUT (full)

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project existing = findProjectOrThrow(projectId);

        ensureUniqueTitle(projectId, existing.getOwner().getDeveloperId(),
                projectMapper.clean(requestDTO.getTitle()));

        projectMapper.applyReplace(existing, requestDTO);
        return projectMapper.toResponse(projectRepository.save(existing));
    }

    // ----------------------------------------------------------- PATCH (partial)

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project existing = findProjectOrThrow(projectId);

        // Only check the title if the client actually sent one.
        if (requestDTO.getTitle() != null) {
            ensureUniqueTitle(projectId, existing.getOwner().getDeveloperId(),
                    projectMapper.clean(requestDTO.getTitle()));
        }

        projectMapper.applyPatch(existing, requestDTO);
        return projectMapper.toResponse(projectRepository.save(existing));
    }

    // ----------------------------------------------------------------- helpers

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project not found with id " + projectId));
    }

    /**
     * Duplicate rule: the same owner cannot have two projects with the same title (case-insensitive).
     * currentId is the project being updated (null on create) so a project never conflicts with itself.
     */
    private void ensureUniqueTitle(Long currentId, Long ownerId, String title) {
        if (title == null) {
            return;
        }
        projectRepository.findByOwner_DeveloperIdAndTitleIgnoreCase(ownerId, title)
                .filter(found -> currentId == null || !found.getProjectId().equals(currentId))
                .ifPresent(found -> {
                    throw new DuplicateResourceException(
                            "This owner already has a project titled '" + title + "'");
                });
    }
}
