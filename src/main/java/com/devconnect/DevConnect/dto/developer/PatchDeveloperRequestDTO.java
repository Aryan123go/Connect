package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Body of PATCH /api/v1/developers/{id}  (PARTIAL update).
 *
 * Contract:
 *  - Every field is optional. An OMITTED field is left unchanged.
 *  - An explicit JSON null is treated exactly like an omitted field (unchanged),
 *    because a plain DTO cannot tell "missing" and "null" apart.
 *  - To clear an optional text field (city, githubUrl, linkedinUrl) send an empty string "".
 *  - skillIds: omitted/null = unchanged; [] = remove all skills; [1,2] = replace with those skills.
 *  - Required fields (name, email, phoneNumber, bio, yearsOfExperience) can be changed but never cleared.
 */
public class PatchDeveloperRequestDTO {

    @Pattern(regexp = ".*\\S.*", message = "Name must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Pattern(regexp = ".*\\S.*", message = "Email must not be blank")
    @Email(message = "Email must be a valid email address")
    private String email;

    @Pattern(regexp = "^\\+?[0-9]{10,15}$",
            message = "Phone number must be 10-15 digits, optionally starting with +")
    private String phoneNumber;

    @Pattern(regexp = ".*\\S.*", message = "Bio must not be blank")
    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @PositiveOrZero(message = "Years of experience cannot be negative")
    @DecimalMax(value = "60.0", message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
    private String githubUrl;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedinUrl;

    private List<Long> skillIds;

    public PatchDeveloperRequestDTO() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }

    public List<Long> getSkillIds() { return skillIds; }
    public void setSkillIds(List<Long> skillIds) { this.skillIds = skillIds; }
}
