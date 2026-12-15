package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Converts between Developer entities and Developer DTOs. Used only by the service layer.
 * It never touches the database: related Skill entities are resolved by the service
 * (through SkillRepository) and passed in.
 */
@Component
public class DeveloperMapper {

    /** Trims text; blank becomes null. Public so the service can normalise values before duplicate checks. */
    public String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    // ---------------- Request DTO -> entity ----------------

    /** POST: builds a NEW entity. id / createdAt / updatedAt are left for JPA to fill. */
    public Developer toEntity(CreateDeveloperRequestDTO dto, List<Skill> skills) {
        Developer developer = new Developer();
        developer.setName(clean(dto.getName()));
        developer.setEmail(clean(dto.getEmail()));
        developer.setPhoneNumber(clean(dto.getPhoneNumber()));
        developer.setBio(clean(dto.getBio()));
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setCity(clean(dto.getCity()));
        developer.setGithubInURL(clean(dto.getGithubUrl()));
        developer.setLinkedInURL(clean(dto.getLinkedinUrl()));
        developer.setSkills(skills);
        return developer;
    }

    /** PUT: every permitted field is overwritten (optional ones become null when absent). */
    public void applyReplace(Developer developer, UpdateDeveloperRequestDTO dto, List<Skill> skills) {
        developer.setName(clean(dto.getName()));
        developer.setEmail(clean(dto.getEmail()));
        developer.setPhoneNumber(clean(dto.getPhoneNumber()));
        developer.setBio(clean(dto.getBio()));
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setCity(clean(dto.getCity()));
        developer.setGithubInURL(clean(dto.getGithubUrl()));
        developer.setLinkedInURL(clean(dto.getLinkedinUrl()));
        developer.setSkills(skills);
    }

    /**
     * PATCH: only non-null DTO fields are applied.
     * Optional text fields: "" clears them (clean("") == null). Required fields are never cleared.
     * skills == null means "leave skills unchanged".
     */
    public void applyPatch(Developer developer, PatchDeveloperRequestDTO dto, List<Skill> skills) {
        if (dto.getName() != null) {
            developer.setName(clean(dto.getName()));
        }
        if (dto.getEmail() != null) {
            developer.setEmail(clean(dto.getEmail()));
        }
        if (dto.getPhoneNumber() != null) {
            developer.setPhoneNumber(clean(dto.getPhoneNumber()));
        }
        if (dto.getBio() != null) {
            developer.setBio(clean(dto.getBio()));
        }
        if (dto.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(dto.getYearsOfExperience());
        }
        if (dto.getCity() != null) {
            developer.setCity(clean(dto.getCity()));
        }
        if (dto.getGithubUrl() != null) {
            developer.setGithubInURL(clean(dto.getGithubUrl()));
        }
        if (dto.getLinkedinUrl() != null) {
            developer.setLinkedInURL(clean(dto.getLinkedinUrl()));
        }
        if (skills != null) {
            developer.setSkills(skills);
        }
    }

    // ---------------- Entity -> response DTO ----------------

    public DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedinUrl(developer.getLinkedInURL());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        List<SkillSummaryDTO> skillDtos = new ArrayList<>();
        if (developer.getSkills() != null) {
            for (Skill skill : developer.getSkills()) {
                skillDtos.add(new SkillSummaryDTO(skill.getSkillId(), skill.getName(), skill.getCategory()));
            }
            skillDtos.sort(Comparator.comparing(SkillSummaryDTO::getName, String.CASE_INSENSITIVE_ORDER));
        }
        response.setSkills(skillDtos);
        return response;
    }

    public List<DeveloperResponseDTO> toResponseList(List<Developer> developers) {
        List<DeveloperResponseDTO> responses = new ArrayList<>();
        for (Developer developer : developers) {
            responses.add(toResponse(developer));
        }
        return responses;
    }
}
