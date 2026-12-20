package com.careertrack.repository;

import com.careertrack.entity.PreparationSession;
import com.careertrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PreparationSessionRepository extends JpaRepository<PreparationSession, Long> {
    List<PreparationSession> findByStudentOrderBySessionDateDesc(User student);
    List<PreparationSession> findByStudentAndSessionDateGreaterThanEqualOrderBySessionDateAsc(User student, LocalDate date);
    
    @Query("SELECT COALESCE(SUM(p.studyMinutes), 0) FROM PreparationSession p WHERE p.student = :student")
    Long sumTotalStudyMinutes(User student);
    Optional<PreparationSession> findByIdAndStudent(Long id, User student);
}