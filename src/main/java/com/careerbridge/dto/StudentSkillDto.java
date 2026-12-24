package com.careerbridge.dto;

import com.careerbridge.entity.ProficiencyLevel;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class StudentSkillDto {

    private Long skillId;

    @Size(max = 80, message = "Skill name cannot exceed 80 characters")
    private String newSkillName;

    @NotNull(message = "Proficiency level is required")
    private ProficiencyLevel proficiency;

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public String getNewSkillName() {
        return newSkillName;
    }

    public void setNewSkillName(String newSkillName) {
        this.newSkillName = newSkillName;
    }

    public ProficiencyLevel getProficiency() {
        return proficiency;
    }

    public void setProficiency(ProficiencyLevel proficiency) {
        this.proficiency = proficiency;
    }
}
