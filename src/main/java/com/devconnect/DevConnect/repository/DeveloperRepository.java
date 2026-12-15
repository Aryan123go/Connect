package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Standard CRUD (save, findById, findAll, existsById, ...) comes from JpaRepository.
 * Below: derived queries for field lookups + custom JPQL for the skill search.
 */
@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ---- Derived queries (Spring builds the SQL from the method name) ----

    Optional<Developer> findByEmail(String email);

    /** Case-insensitive e-mail lookup, used for duplicate checks. */
    Optional<Developer> findByEmailIgnoreCase(String email);

    List<Developer> findByEmailContaining(String domainName);

    Optional<Developer> findByPhoneNumber(String phoneNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    // ---- JPQL (entity + property names, NOT table/column names) ----

    /** Lookups on the unique GitHub / LinkedIn URL fields (property names are githubInURL / linkedInURL). */
    @Query("SELECT d FROM Developer d WHERE d.githubInURL = :url")
    Optional<Developer> findByGithubUrl(@Param("url") String url);

    @Query("SELECT d FROM Developer d WHERE d.linkedInURL = :url")
    Optional<Developer> findByLinkedinUrl(@Param("url") String url);

    /**
     * Skill-based search: developers that have a skill with this name (case-insensitive).
     * DISTINCT prevents the same developer being returned once per matching join row.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findDevelopersBySkill(@Param("skillName") String skillName);
}
