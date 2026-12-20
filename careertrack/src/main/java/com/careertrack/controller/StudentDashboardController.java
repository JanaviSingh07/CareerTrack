package com.careertrack.controller;

import com.careertrack.entity.StudentProfile;
import com.careertrack.entity.User;
import com.careertrack.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/student")
public class StudentDashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private InterviewService interviewService;

    @Autowired
    private ReadinessScoreService readinessService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CampusDriveService driveService;

    @ModelAttribute
    public void addCommonAttributes(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails != null) {
            User user = userService.findByEmail(userDetails.getUsername()).orElse(null);
            model.addAttribute("currentUser", user);
            if (user != null) {
                model.addAttribute("unreadNotifCount", notificationService.getUnreadCount(user));
            }
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        StudentProfile profile = studentService.getProfileByUser(student).orElse(new StudentProfile());

        long totalApps = applicationService.getTotalApplicationsCount(student);
        long scheduledInterviews = interviewService.getScheduledCount(student);
        long offersReceived = applicationService.getCountByStatus(student, "Offer Received");
        int profileCompletion = studentService.calculateProfileCompletion(student);
        ReadinessScoreService.ReadinessReport readiness = readinessService.computeReadiness(student);
        Map<String, Long> statusBreakdown = applicationService.getStatusCounts(student);

        model.addAttribute("student", student);
        model.addAttribute("profile", profile);
        model.addAttribute("totalApps", totalApps);
        model.addAttribute("scheduledInterviews", scheduledInterviews);
        model.addAttribute("offersReceived", offersReceived);
        model.addAttribute("profileCompletion", profileCompletion);
        model.addAttribute("readinessScore", readiness.getTotalScore());
        model.addAttribute("readinessReport", readiness);
        model.addAttribute("recentApps", applicationService.getRecentApplications(student));
        model.addAttribute("upcomingInterviews", interviewService.getTopUpcomingInterviews(student));
        model.addAttribute("announcements", notificationService.getRecentAnnouncements());
        model.addAttribute("activeDrives", driveService.getActiveDrives());
        model.addAttribute("statusBreakdown", statusBreakdown);

        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String viewProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        StudentProfile profile = studentService.getProfileByUser(student).orElse(new StudentProfile());
        model.addAttribute("student", student);
        model.addAttribute("profile", profile);
        return "student/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @ModelAttribute StudentProfile profileForm,
                                RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        studentService.updateProfile(student, profileForm);
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
        return "redirect:/student/profile";
    }
}