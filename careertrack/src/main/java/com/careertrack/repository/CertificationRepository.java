package com.careertrack.repository;

import com.careertrack.entity.Certification;
import com.careertrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CertificationRepository extends JpaRepository<Certification, Long> {
    List<Certification> findByStudentOrderByIssueDateDesc(User student);
    long countByStudent(User student);
    Optional<Certification> findByIdAndStudent(Long id, User student);
}