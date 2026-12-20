package com.careertrack.repository;

import com.careertrack.entity.Skill;
import com.careertrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByStudentOrderByCategoryAsc(User student);
    long countByStudent(User student);
    Optional<Skill> findByIdAndStudent(Long id, User student);
}