package com.careertrack.repository;

import com.careertrack.entity.JobApplication;
import com.careertrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByStudentOrderByAppliedDateDesc(User student);
    List<JobApplication> findByStudentAndStatusOrderByAppliedDateDesc(User student, String status);
    long countByStudent(User student);
    long countByStudentAndStatus(User student, String status);

    @Query("SELECT j.status, COUNT(j) FROM JobApplication j WHERE j.student = :student GROUP BY j.status")
    List<Object[]> countApplicationsByStatus(User student);

    List<JobApplication> findTop5ByStudentOrderByAppliedDateDesc(User student);
}