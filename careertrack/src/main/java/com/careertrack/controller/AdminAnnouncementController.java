package com.careertrack.controller;

import com.careertrack.entity.Announcement;
import com.careertrack.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/announcements")
public class AdminAnnouncementController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public String listAnnouncements(Model model) {
        model.addAttribute("announcements", notificationService.getAllAnnouncements());
        model.addAttribute("newAnnouncement", new Announcement());
        return "admin/announcements";
    }

    @PostMapping("/save")
    public String saveAnnouncement(@ModelAttribute Announcement announcement, RedirectAttributes redirectAttributes) {
        announcement.setId(null);
        notificationService.createAnnouncement(announcement);
        notificationService.createNotification(null, "Placement Announcement", announcement.getTitle(), "SYSTEM", "/student/dashboard");
        redirectAttributes.addFlashAttribute("successMessage", "Announcement posted and sent to students!");
        return "redirect:/admin/announcements";
    }

    @PostMapping("/delete/{id}")
    public String deleteAnnouncement(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        notificationService.deleteAnnouncement(id);
        redirectAttributes.addFlashAttribute("successMessage", "Announcement deleted.");
        return "redirect:/admin/announcements";
    }
}