package com.careertrack.controller;

import com.careertrack.entity.JobApplication;
import com.careertrack.entity.User;
import com.careertrack.service.ApplicationService;
import com.careertrack.service.NotificationService;
import com.careertrack.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/student/applications")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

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
    public String listApplications(@AuthenticationPrincipal UserDetails userDetails,
                                   @RequestParam(value = "status", required = false) String statusFilter,
                                   Model model) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        List<JobApplication> apps;
        if (statusFilter != null && !statusFilter.isEmpty() && !"ALL".equalsIgnoreCase(statusFilter)) {
            apps = applicationService.getApplicationsByStatus(student, statusFilter);
        } else {
            apps = applicationService.getApplicationsByStudent(student);
        }

        model.addAttribute("applications", apps);
        model.addAttribute("currentFilter", statusFilter != null ? statusFilter : "ALL");
        model.addAttribute("totalCount", applicationService.getTotalApplicationsCount(student));
        model.addAttribute("statusCounts", applicationService.getStatusCounts(student));
        model.addAttribute("newApplication", new JobApplication());
        return "student/applications";
    }

    @PostMapping("/save")
    public String saveApplication(@AuthenticationPrincipal UserDetails userDetails,
                                  @ModelAttribute JobApplication application,
                                  RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        application.setId(null);
        application.setStudent(student);
        applicationService.saveApplication(application);
        redirectAttributes.addFlashAttribute("successMessage", "Job application saved successfully!");
        return "redirect:/student/applications";
    }

    @PostMapping("/update-status")
    public String updateStatus(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam("id") Long id,
                               @RequestParam("status") String status,
                               RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        applicationService.getApplicationById(id).ifPresent(app -> {
            if (app.getStudent().getId().equals(student.getId())) {
                app.setStatus(status);
                applicationService.saveApplication(app);
                if ("Offer Received".equals(status)) {
                    notificationService.createNotification(student, "Congratulations!", "You recorded an Offer Received for " + app.getCompanyName() + "!", "APPLICATION", "/student/applications");
                }
            }
        });
        redirectAttributes.addFlashAttribute("successMessage", "Application status updated!");
        return "redirect:/student/applications";
    }

    @PostMapping("/delete/{id}")
    public String deleteApplication(@AuthenticationPrincipal UserDetails userDetails,
                                    @PathVariable("id") Long id,
                                    RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        applicationService.getApplicationById(id).ifPresent(app -> {
            if (app.getStudent().getId().equals(student.getId())) {
                applicationService.deleteApplication(id);
            }
        });
        redirectAttributes.addFlashAttribute("successMessage", "Application deleted successfully.");
        return "redirect:/student/applications";
    }
}