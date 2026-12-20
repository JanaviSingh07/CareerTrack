package com.careertrack.repository;

import com.careertrack.entity.Interview;
import com.careertrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByStudentOrderByInterviewDateAsc(User student);
    List<Interview> findByStudentAndInterviewDateGreaterThanEqualOrderByInterviewDateAsc(User student, LocalDate date);
    List<Interview> findByStudentAndInterviewDateLessThanOrderByInterviewDateDesc(User student, LocalDate date);
    long countByStudent(User student);
    long countByStudentAndStatus(User student, String status);
    List<Interview> findTop5ByStudentAndInterviewDateGreaterThanEqualOrderByInterviewDateAsc(User student, LocalDate date);
}