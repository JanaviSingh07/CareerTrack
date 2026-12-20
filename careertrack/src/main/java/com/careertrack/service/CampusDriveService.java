package com.careertrack.service;

import com.careertrack.entity.CampusDrive;
import com.careertrack.repository.CampusDriveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CampusDriveService {

    @Autowired
    private CampusDriveRepository driveRepository;

    public List<CampusDrive> getActiveDrives() {
        return driveRepository.findByActiveTrueOrderByDriveDateAsc();
    }

    public List<CampusDrive> getAllDrives() {
        return driveRepository.findAllByOrderByPostedAtDesc();
    }

    public Optional<CampusDrive> getDriveById(Long id) {
        return driveRepository.findById(id);
    }

    public CampusDrive saveDrive(CampusDrive drive) {
        return driveRepository.save(drive);
    }

    public void deleteDrive(Long id) {
        driveRepository.deleteById(id);
    }

    public long getActiveCount() {
        return driveRepository.countByActiveTrue();
    }
}