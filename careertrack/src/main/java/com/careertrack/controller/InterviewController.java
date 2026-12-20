package com.careertrack.controller;

import com.careertrack.entity.Interview;
import com.careertrack.entity.User;
import com.careertrack.service.ApplicationService;
import com.careertrack.service.InterviewService;
import com.careertrack.service.NotificationService;
import com.careertrack.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student/interviews")
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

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
    public String listInterviews(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("upcomingInterviews", interviewService.getUpcomingInterviews(student));
        model.addAttribute("pastInterviews", interviewService.getPastInterviews(student));
        model.addAttribute("applications", applicationService.getApplicationsByStudent(student));
        model.addAttribute("newInterview", new Interview());
        return "student/interviews";
    }

    @PostMapping("/save")
    public String saveInterview(@AuthenticationPrincipal UserDetails userDetails,
                                @ModelAttribute Interview interview,
                                @RequestParam(value = "applicationId", required = false) Long applicationId,
                                RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        interview.setId(null);
        interview.setStudent(student);
        if (applicationId != null) {
            applicationService.getApplicationById(applicationId).ifPresent(interview::setJobApplication);
        }
        interviewService.saveInterview(interview);
        notificationService.createNotification(student, "Interview Scheduled", "Interview with " + interview.getCompanyName() + " on " + interview.getInterviewDate() + " has been added.", "INTERVIEW", "/student/interviews");
        redirectAttributes.addFlashAttribute("successMessage", "Interview saved successfully!");
        return "redirect:/student/interviews";
    }

    @PostMapping("/update-status")
    public String updateStatus(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam("id") Long id,
                               @RequestParam("status") String status,
                               @RequestParam(value = "feedback", required = false) String feedback,
                               RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        interviewService.getInterviewById(id).ifPresent(item -> {
            if (item.getStudent().getId().equals(student.getId())) {
                item.setStatus(status);
                if (feedback != null) item.setFeedback(feedback);
                interviewService.saveInterview(item);
            }
        });
        redirectAttributes.addFlashAttribute("successMessage", "Interview status updated!");
        return "redirect:/student/interviews";
    }

    @PostMapping("/delete/{id}")
    public String deleteInterview(@AuthenticationPrincipal UserDetails userDetails,
                                  @PathVariable("id") Long id,
                                  RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        interviewService.getInterviewById(id).ifPresent(item -> {
            if (item.getStudent().getId().equals(student.getId())) {
                interviewService.deleteInterview(id);
            }
        });
        redirectAttributes.addFlashAttribute("successMessage", "Interview record deleted.");
        return "redirect:/student/interviews";
    }
}