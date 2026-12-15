package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;

/** One member of a project: who they are, their role and when they joined. */
public class ProjectMemberSummaryDTO {

    private Long developerId;
    private String name;
    private String memberRole;
    private LocalDateTime joinedAt;

    public ProjectMemberSummaryDTO() {}

    public ProjectMemberSummaryDTO(Long developerId, String name, String memberRole, LocalDateTime joinedAt) {
        this.developerId = developerId;
        this.name = name;
        this.memberRole = memberRole;
        this.joinedAt = joinedAt;
    }

    public Long getDeveloperId() { return developerId; }
    public void setDeveloperId(Long developerId) { this.developerId = developerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMemberRole() { return memberRole; }
    public void setMemberRole(String memberRole) { this.memberRole = memberRole; }

    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }
}
