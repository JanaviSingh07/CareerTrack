package com.careertrack.controller;

import com.careertrack.entity.User;
import com.careertrack.service.CampusDriveService;
import com.careertrack.service.NotificationService;
import com.careertrack.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    @Autowired
    private UserService userService;

    @Autowired
    private CampusDriveService driveService;

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/")
    public String index(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getName())) {
            // Check roles
            boolean isAdmin = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            return isAdmin ? "redirect:/admin/dashboard" : "redirect:/student/dashboard";
        }
        model.addAttribute("activeDrives", driveService.getActiveDrives());
        model.addAttribute("announcements", notificationService.getRecentAnnouncements());
        return "index";
    }

    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                        @RequestParam(value = "logout", required = false) String logout,
                        Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid email or password. Please try again.");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "You have been logged out successfully.");
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@RequestParam("name") String name,
                                 @RequestParam("email") String email,
                                 @RequestParam("password") String password,
                                 @RequestParam("rollNumber") String rollNumber,
                                 @RequestParam("phone") String phone,
                                 @RequestParam("department") String department,
                                 @RequestParam(value = "batchYear", defaultValue = "2025") Integer batchYear,
                                 @RequestParam(value = "cgpa", defaultValue = "7.5") Double cgpa,
                                 Model model) {
        try {
            User student = userService.registerStudent(name, email, password, rollNumber, phone, department, batchYear, cgpa);
            notificationService.createNotification(student, "Welcome to CareerTrack!", "Start by completing your profile, uploading your primary resume, and taking an aptitude test.", "SYSTEM", "/student/dashboard");
            return "redirect:/login?registered=true";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "register";
        }
    }
}