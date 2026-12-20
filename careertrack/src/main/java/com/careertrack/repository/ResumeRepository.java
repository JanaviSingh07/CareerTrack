package com.careertrack.repository;

import com.careertrack.entity.ResumeDocument;
import com.careertrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<ResumeDocument, Long> {
    List<ResumeDocument> findByStudentOrderByUploadedAtDesc(User student);
    Optional<ResumeDocument> findByStudentAndPrimaryResumeTrue(User student);
    long countByStudent(User student);
}