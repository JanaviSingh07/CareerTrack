package com.careertrack.controller;

import com.careertrack.entity.StudentProfile;
import com.careertrack.entity.User;
import com.careertrack.repository.JobApplicationRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private CampusDriveService driveService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private JobApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReadinessScoreService readinessService;

    @GetMapping("/dashboard")
    public String adminDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        long totalStudents = userRepository.countByRole("ROLE_STUDENT");
        long totalDrives = driveService.getActiveCount();
        long totalApplications = applicationRepository.count();

        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("totalDrives", totalDrives);
        model.addAttribute("totalApplications", totalApplications);
        model.addAttribute("recentAnnouncements", notificationService.getRecentAnnouncements());
        model.addAttribute("activeDrives", driveService.getActiveDrives());
        model.addAttribute("students", studentService.getAllStudents());

        return "admin/dashboard";
    }

    @GetMapping("/students")
    public String listStudents(Model model) {
        List<User> students = studentService.getAllStudents();
        model.addAttribute("students", students);
        return "admin/students";
    }

    @GetMapping("/students/{id}")
    public String viewStudentDetail(@PathVariable("id") Long id, Model model) {
        User student = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Student not found"));
        StudentProfile profile = studentService.getProfileByUser(student).orElse(new StudentProfile());
        ReadinessScoreService.ReadinessReport readiness = readinessService.computeReadiness(student);

        model.addAttribute("student", student);
        model.addAttribute("profile", profile);
        model.addAttribute("readiness", readiness);
        return "admin/student-detail";
    }
}