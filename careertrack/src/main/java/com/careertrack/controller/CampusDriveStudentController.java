package com.careertrack.controller;

import com.careertrack.entity.CampusDrive;
import com.careertrack.entity.JobApplication;
import com.careertrack.entity.User;
import com.careertrack.service.ApplicationService;
import com.careertrack.service.CampusDriveService;
import com.careertrack.service.NotificationService;
import com.careertrack.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/student/drives")
public class CampusDriveStudentController {

    @Autowired
    private CampusDriveService driveService;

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
    public String listDrives(Model model) {
        List<CampusDrive> drives = driveService.getActiveDrives();
        model.addAttribute("drives", drives);
        return "student/drives";
    }

    @PostMapping("/apply/{id}")
    public String applyToDrive(@AuthenticationPrincipal UserDetails userDetails,
                               @PathVariable("id") Long id,
                               RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        Optional<CampusDrive> opt = driveService.getDriveById(id);
        if (opt.isPresent()) {
            CampusDrive drive = opt.get();
            JobApplication app = new JobApplication();
            app.setStudent(student);
            app.setCompanyName(drive.getCompanyName());
            app.setJobTitle(drive.getJobRole());
            app.setJobLocation(drive.getJobLocation());
            app.setSalaryPackage(drive.getSalaryPackage());
            app.setJobType("Full-time");
            app.setStatus("Applied");
            app.setAppliedDate(LocalDate.now());
            app.setNotes("Applied via CareerTrack Campus Drive.");
            applicationService.saveApplication(app);

            notificationService.createNotification(student, "Application Submitted", "You successfully applied for " + drive.getCompanyName() + " - " + drive.getJobRole(), "APPLICATION", "/student/applications");
            redirectAttributes.addFlashAttribute("successMessage", "Successfully applied to " + drive.getCompanyName() + " campus drive! Application tracked in your tracker.");
        }
        return "redirect:/student/drives";
    }
}