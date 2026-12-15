package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository,
                                DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.developerMapper = developerMapper;
    }

    // ------------------------------------------------------------------ create

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO requestDTO) {
        ensureUnique(null,
                developerMapper.clean(requestDTO.getEmail()),
                developerMapper.clean(requestDTO.getPhoneNumber()),
                developerMapper.clean(requestDTO.getGithubUrl()),
                developerMapper.clean(requestDTO.getLinkedinUrl()));

        List<Skill> skills = resolveSkills(requestDTO.getSkillIds());
        Developer saved = developerRepository.save(developerMapper.toEntity(requestDTO, skills));
        return developerMapper.toResponse(saved);
    }

    // -------------------------------------------------------------------- read

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerMapper.toResponseList(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return developerMapper.toResponse(findDeveloperOrThrow(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return new ArrayList<>();
        }
        return developerMapper.toResponseList(developerRepository.findDevelopersBySkill(skill.trim()));
    }

    // ------------------------------------------------------------- PUT (full)

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer existing = findDeveloperOrThrow(developerId);

        ensureUnique(developerId,
                developerMapper.clean(requestDTO.getEmail()),
                developerMapper.clean(requestDTO.getPhoneNumber()),
                developerMapper.clean(requestDTO.getGithubUrl()),
                developerMapper.clean(requestDTO.getLinkedinUrl()));

        List<Skill> skills = resolveSkills(requestDTO.getSkillIds());
        developerMapper.applyReplace(existing, requestDTO, skills);

        return developerMapper.toResponse(developerRepository.save(existing));
    }

    // ----------------------------------------------------------- PATCH (partial)

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer existing = findDeveloperOrThrow(developerId);

        // Only check uniqueness for fields the client actually sent.
        ensureUnique(developerId,
                requestDTO.getEmail() == null ? null : developerMapper.clean(requestDTO.getEmail()),
                requestDTO.getPhoneNumber() == null ? null : developerMapper.clean(requestDTO.getPhoneNumber()),
                requestDTO.getGithubUrl() == null ? null : developerMapper.clean(requestDTO.getGithubUrl()),
                requestDTO.getLinkedinUrl() == null ? null : developerMapper.clean(requestDTO.getLinkedinUrl()));

        // null skillIds = leave skills untouched
        List<Skill> skills = requestDTO.getSkillIds() == null ? null : resolveSkills(requestDTO.getSkillIds());
        developerMapper.applyPatch(existing, requestDTO, skills);

        return developerMapper.toResponse(developerRepository.save(existing));
    }

    // ----------------------------------------------------------------- helpers

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer not found with id " + developerId));
    }

    /**
     * Turns skill IDs into Skill entities through the repository.
     * Duplicate IDs are collapsed; any unknown ID gives a 404.
     */
    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        List<Skill> found = skillRepository.findAllById(uniqueIds);

        if (found.size() != uniqueIds.size()) {
            Set<Long> missing = new LinkedHashSet<>(uniqueIds);
            for (Skill skill : found) {
                missing.remove(skill.getSkillId());
            }
            throw new ResourceNotFoundException("Skill(s) not found with id(s): " + missing);
        }
        return new ArrayList<>(found);
    }

    /**
     * Duplicate rule: email, phone number, GitHub URL and LinkedIn URL must each be unique.
     * currentId is the developer being updated (null on create) so a developer never
     * conflicts with themselves. A null value means "not being set / not checked".
     */
    private void ensureUnique(Long currentId, String email, String phone, String github, String linkedin) {
        if (email != null) {
            conflictIfOther(developerRepository.findByEmailIgnoreCase(email), currentId, "email");
        }
        if (phone != null) {
            conflictIfOther(developerRepository.findByPhoneNumber(phone), currentId, "phone number");
        }
        if (github != null) {
            conflictIfOther(developerRepository.findByGithubUrl(github), currentId, "GitHub URL");
        }
        if (linkedin != null) {
            conflictIfOther(developerRepository.findByLinkedinUrl(linkedin), currentId, "LinkedIn URL");
        }
    }

    private void conflictIfOther(Optional<Developer> existing, Long currentId, String fieldName) {
        if (existing.isPresent()
                && (currentId == null || !existing.get().getDeveloperId().equals(currentId))) {
            throw new DuplicateResourceException("A developer with this " + fieldName + " already exists");
        }
    }
}
