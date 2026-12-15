package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Standard CRUD (save, findById, findAll, ...) comes from JpaRepository.
 * Below: a derived query for the duplicate rule + custom JPQL for the relationship-based lookups.
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ---- Derived query ----

    /** Duplicate rule: one owner cannot have two projects with the same title (case-insensitive). */
    Optional<Project> findByOwner_DeveloperIdAndTitleIgnoreCase(Long ownerId, String title);

    // ---- JPQL (entity + property names, NOT table/column names) ----

    /**
     * Projects a developer is involved in: owned by them OR where they are a member.
     * DISTINCT prevents a project appearing twice (owner is also a member row).
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);

    /**
     * Skill-based search: projects whose owner or any member has a skill with this name (case-insensitive).
     * (Project has no skill field of its own; skills live on Developer.)
     * DISTINCT prevents duplicates caused by the joins over members and skills.
     */
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.owner o LEFT JOIN o.skills os " +
            "LEFT JOIN p.members m LEFT JOIN m.developer md LEFT JOIN md.skills ms " +
            "WHERE LOWER(os.name) = LOWER(:skillName) OR LOWER(ms.name) = LOWER(:skillName)")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);
}
