package com.careertrack.controller;

import com.careertrack.entity.CampusDrive;
import com.careertrack.service.CampusDriveService;
import com.careertrack.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/drives")
public class AdminDriveController {

    @Autowired
    private CampusDriveService driveService;

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public String listDrives(Model model) {
        model.addAttribute("drives", driveService.getAllDrives());
        model.addAttribute("newDrive", new CampusDrive());
        return "admin/drives";
    }

    @PostMapping("/save")
    public String saveDrive(@ModelAttribute CampusDrive drive, RedirectAttributes redirectAttributes) {
        drive.setId(null);
        driveService.saveDrive(drive);
        // Broadcast notification to all students
        notificationService.createNotification(null, "New Placement Drive: " + drive.getCompanyName(), "Role: " + drive.getJobRole() + " | Package: " + drive.getSalaryPackage() + ". Apply now!", "DRIVE", "/student/drives");
        redirectAttributes.addFlashAttribute("successMessage", "Campus drive published and broadcasted successfully!");
        return "redirect:/admin/drives";
    }

    @PostMapping("/delete/{id}")
    public String deleteDrive(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        driveService.deleteDrive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Campus drive deleted.");
        return "redirect:/admin/drives";
    }
}