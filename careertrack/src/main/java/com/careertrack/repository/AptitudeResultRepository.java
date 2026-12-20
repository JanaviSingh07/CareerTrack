package com.careertrack.repository;

import com.careertrack.entity.AptitudeResult;
import com.careertrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AptitudeResultRepository extends JpaRepository<AptitudeResult, Long> {
    List<AptitudeResult> findByStudentOrderByCompletedAtDesc(User student);
    
    @Query("SELECT COALESCE(AVG(r.scorePercentage), 0.0) FROM AptitudeResult r WHERE r.student = :student")
    Double getAverageScorePercentage(User student);
}