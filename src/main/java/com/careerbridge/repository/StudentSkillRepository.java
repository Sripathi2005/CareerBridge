package com.careerbridge.repository;

import com.careerbridge.entity.StudentSkill;
import com.careerbridge.entity.StudentSkillId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentSkillRepository extends JpaRepository<StudentSkill, StudentSkillId> {
    List<StudentSkill> findByStudent_StudentIdOrderBySkill_SkillNameAsc(Long studentId);
    long countByStudent_StudentId(Long studentId);
    void deleteByStudent_StudentIdAndSkill_SkillId(Long studentId, Long skillId);
}
