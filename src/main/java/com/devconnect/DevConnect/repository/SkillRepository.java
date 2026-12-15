package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    // findAllById(...) is inherited and is used to resolve skillIds from request DTOs.
    Optional<Skill> findByNameIgnoreCase(String name);
}
