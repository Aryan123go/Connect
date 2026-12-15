package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Converts between Project entities and Project DTOs. Used only by the service layer.
 * It never touches the database: the owner Developer is resolved by the service and passed in.
 */
@Component
public class ProjectMapper {

    /** Trims text; blank becomes null. */
    public String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    // ---------------- Request DTO -> entity ----------------

    /** POST: builds a NEW project. The owner is also enrolled as a member with role OWNER. */
    public Project toEntity(CreateProjectRequestDTO dto, Developer owner) {
        Project project = new Project();
        project.setTitle(clean(dto.getTitle()));
        project.setDescription(clean(dto.getDescription()));
        project.setStatus(dto.getStatus() == null ? ProjectStatus.OPEN : dto.getStatus());
        project.setOwner(owner);

        ProjectMember ownerMembership = new ProjectMember();
        ownerMembership.setDeveloper(owner);
        ownerMembership.setMemberRole(MemberRole.OWNER);
        project.addMember(ownerMembership);
        return project;
    }

    /** PUT: overwrites every editable field. Owner, members, id and timestamps are untouched. */
    public void applyReplace(Project project, UpdateProjectRequestDTO dto) {
        project.setTitle(clean(dto.getTitle()));
        project.setDescription(clean(dto.getDescription()));
        project.setStatus(dto.getStatus());
    }

    /** PATCH: only non-null DTO fields are applied. */
    public void applyPatch(Project project, PatchProjectRequestDTO dto) {
        if (dto.getTitle() != null) {
            project.setTitle(clean(dto.getTitle()));
        }
        if (dto.getDescription() != null) {
            project.setDescription(clean(dto.getDescription()));
        }
        if (dto.getStatus() != null) {
            project.setStatus(dto.getStatus());
        }
    }

    // ---------------- Entity -> response DTO ----------------

    public ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setId(project.getProjectId());
        response.setTitle(project.getTitle());
        response.setDescription(project.getDescription());
        response.setStatus(project.getStatus());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());

        Developer owner = project.getOwner();
        if (owner != null) {
            response.setOwner(new DeveloperSummaryDTO(owner.getDeveloperId(), owner.getName(), owner.getEmail()));
        }

        List<ProjectMemberSummaryDTO> memberDtos = new ArrayList<>();
        if (project.getMembers() != null) {
            for (ProjectMember member : project.getMembers()) {
                Developer d = member.getDeveloper();
                memberDtos.add(new ProjectMemberSummaryDTO(
                        d.getDeveloperId(),
                        d.getName(),
                        member.getMemberRole() == null ? null : member.getMemberRole().name(),
                        member.getJoinedAt()));
            }
            memberDtos.sort(Comparator.comparing(ProjectMemberSummaryDTO::getDeveloperId));
        }
        response.setMembers(memberDtos);
        return response;
    }

    public List<ProjectResponseDTO> toResponseList(List<Project> projects) {
        List<ProjectResponseDTO> responses = new ArrayList<>();
        for (Project project : projects) {
            responses.add(toResponse(project));
        }
        return responses;
    }
}
