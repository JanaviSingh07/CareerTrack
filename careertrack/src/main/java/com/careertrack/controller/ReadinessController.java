package com.careertrack.controller;

import com.careertrack.entity.User;
import com.careertrack.service.NotificationService;
import com.careertrack.service.ReadinessScoreService;
import com.careertrack.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/student/readiness")
public class ReadinessController {

    @Autowired
    private ReadinessScoreService readinessService;

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationService notificationService;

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

    @GetMapping
    public String viewReadiness(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        ReadinessScoreService.ReadinessReport report = readinessService.computeReadiness(student);
        model.addAttribute("report", report);
        return "student/readiness";
    }
}