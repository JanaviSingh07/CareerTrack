package com.careertrack.controller;

import com.careertrack.entity.ResumeDocument;
import com.careertrack.entity.User;
import com.careertrack.service.NotificationService;
import com.careertrack.service.ResumeService;
import com.careertrack.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@Controller
@RequestMapping("/student/resumes")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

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
    public String listResumes(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("resumes", resumeService.getResumesByStudent(student));
        model.addAttribute("primaryResume", resumeService.getPrimaryResume(student).orElse(null));
        return "student/resumes";
    }

    @PostMapping("/upload")
    public String uploadResume(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam("file") MultipartFile file,
                               @RequestParam("description") String description,
                               @RequestParam("versionTag") String versionTag,
                               @RequestParam(value = "isPrimary", defaultValue = "false") boolean isPrimary,
                               RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        try {
            resumeService.uploadResume(student, file, description, versionTag, isPrimary);
            redirectAttributes.addFlashAttribute("successMessage", "Resume uploaded successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Upload failed: " + e.getMessage());
        }
        return "redirect:/student/resumes";
    }

    @PostMapping("/make-primary/{id}")
    public String makePrimary(@AuthenticationPrincipal UserDetails userDetails,
                              @PathVariable("id") Long id,
                              RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        resumeService.setAsPrimary(student, id);
        redirectAttributes.addFlashAttribute("successMessage", "Primary resume updated!");
        return "redirect:/student/resumes";
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadResume(@AuthenticationPrincipal UserDetails userDetails,
                                                   @PathVariable("id") Long id) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        Optional<ResumeDocument> opt = resumeService.getResumeById(id);
        if (!opt.isPresent() || !opt.get().getStudent().getId().equals(student.getId())) {
            return ResponseEntity.notFound().build();
        }

        try {
            ResumeDocument doc = opt.get();
            Path path = Paths.get(doc.getStoredFilePath());
            Resource resource = new UrlResource(path.toUri());
            if (resource.exists() || resource.isReadable()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getOriginalFileName() + "\"")
                        .body(resource);
            }
        } catch (Exception ignored) {}

        return ResponseEntity.notFound().build();
    }

    @PostMapping("/delete/{id}")
    public String deleteResume(@AuthenticationPrincipal UserDetails userDetails,
                               @PathVariable("id") Long id,
                               RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        resumeService.deleteResume(student, id);
        redirectAttributes.addFlashAttribute("successMessage", "Resume removed successfully.");
        return "redirect:/student/resumes";
    }
}