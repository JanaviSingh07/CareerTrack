package com.careertrack.repository;

import com.careertrack.entity.CampusDrive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CampusDriveRepository extends JpaRepository<CampusDrive, Long> {
    List<CampusDrive> findByActiveTrueOrderByDriveDateAsc();
    List<CampusDrive> findAllByOrderByPostedAtDesc();
    long countByActiveTrue();
}