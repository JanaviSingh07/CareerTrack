package com.careertrack.service;

import com.careertrack.entity.StudentProfile;
import com.careertrack.entity.User;
import com.careertrack.repository.StudentProfileRepository;
import com.careertrack.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository profileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional
    public User registerStudent(String name, String email, String rawPassword,
                                String rollNumber, String phone, String department,
                                Integer batchYear, Double cgpa) {
        if (emailExists(email)) {
            throw new IllegalArgumentException("Email is already registered: " + email);
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole("ROLE_STUDENT");
        user.setEnabled(true);
        User savedUser = userRepository.save(user);

        StudentProfile profile = new StudentProfile();
        profile.setUser(savedUser);
        profile.setRollNumber(rollNumber);
        profile.setPhone(phone);
        profile.setDepartment(department);
        profile.setBatchYear(batchYear);
        profile.setCgpa(cgpa);
        profileRepository.save(profile);

        savedUser.setStudentProfile(profile);
        return savedUser;
    }

    public void updatePassword(User user, String newRawPassword) {
        user.setPassword(passwordEncoder.encode(newRawPassword));
        userRepository.save(user);
    }
}