package com.careertrack.service;

import com.careertrack.entity.StudentProfile;
import com.careertrack.entity.User;
import com.careertrack.repository.StudentProfileRepository;
import com.careertrack.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    @Autowired
    private StudentProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    public Optional<StudentProfile> getProfileByUser(User user) {
        return profileRepository.findByUser(user);
    }

    public Optional<StudentProfile> getProfileByUserId(Long userId) {
        return profileRepository.findByUserId(userId);
    }

    @Transactional
    public StudentProfile updateProfile(User user, StudentProfile formProfile) {
        StudentProfile existing = profileRepository.findByUser(user)
                .orElseGet(() -> {
                    StudentProfile p = new StudentProfile();
                    p.setUser(user);
                    return p;
                });

        existing.setRollNumber(formProfile.getRollNumber());
        existing.setPhone(formProfile.getPhone());
        existing.setDepartment(formProfile.getDepartment());
        existing.setBatchYear(formProfile.getBatchYear());
        existing.setCgpa(formProfile.getCgpa());
        existing.setBio(formProfile.getBio());
        existing.setLinkedinUrl(formProfile.getLinkedinUrl());
        existing.setGithubUrl(formProfile.getGithubUrl());
        existing.setPortfolioUrl(formProfile.getPortfolioUrl());

        if (formProfile.getUser() != null && formProfile.getUser().getName() != null) {
            user.setName(formProfile.getUser().getName());
            userRepository.save(user);
        }

        return profileRepository.save(existing);
    }

    public List<User> getAllStudents() {
        return userRepository.findByRole("ROLE_STUDENT");
    }

    public int calculateProfileCompletion(User user) {
        Optional<StudentProfile> opt = profileRepository.findByUser(user);
        if (!opt.isPresent()) return 20;

        StudentProfile p = opt.get();
        int score = 20; // baseline for created user
        if (p.getRollNumber() != null && !p.getRollNumber().trim().isEmpty()) score += 15;
        if (p.getPhone() != null && !p.getPhone().trim().isEmpty()) score += 15;
        if (p.getDepartment() != null && !p.getDepartment().trim().isEmpty()) score += 15;
        if (p.getCgpa() != null && p.getCgpa() > 0) score += 15;
        if (p.getBio() != null && !p.getBio().trim().isEmpty()) score += 10;
        if (p.getLinkedinUrl() != null && !p.getLinkedinUrl().trim().isEmpty()) score += 10;
        return Math.min(score, 100);
    }
}