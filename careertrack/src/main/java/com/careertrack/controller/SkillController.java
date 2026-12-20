package com.careertrack.controller;

import com.careertrack.entity.Certification;
import com.careertrack.entity.Skill;
import com.careertrack.entity.User;
import com.careertrack.service.NotificationService;
import com.careertrack.service.SkillService;
import com.careertrack.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student/skills")
public class SkillController {

    @Autowired
    private SkillService skillService;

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
    public String listSkills(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("skills", skillService.getSkills(student));
        model.addAttribute("certifications", skillService.getCertifications(student));
        model.addAttribute("newSkill", new Skill());
        model.addAttribute("newCert", new Certification());
        return "student/skills";
    }

    @PostMapping("/add-skill")
    public String addSkill(@AuthenticationPrincipal UserDetails userDetails,
                           @ModelAttribute Skill skill,
                           RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        skill.setId(null);
        skill.setStudent(student);
        skillService.saveSkill(skill);
        redirectAttributes.addFlashAttribute("successMessage", "Skill added successfully!");
        return "redirect:/student/skills";
    }

    @PostMapping("/delete-skill/{id}")
    public String deleteSkill(@AuthenticationPrincipal UserDetails userDetails, @PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        skillService.deleteSkill(student, id);
        redirectAttributes.addFlashAttribute("successMessage", "Skill deleted.");
        return "redirect:/student/skills";
    }

    @PostMapping("/add-cert")
    public String addCert(@AuthenticationPrincipal UserDetails userDetails,
                          @ModelAttribute Certification cert,
                          RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        cert.setId(null);
        cert.setStudent(student);
        skillService.saveCertification(cert);
        redirectAttributes.addFlashAttribute("successMessage", "Certification added successfully!");
        return "redirect:/student/skills";
    }

    @PostMapping("/delete-cert/{id}")
    public String deleteCert(@AuthenticationPrincipal UserDetails userDetails, @PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        skillService.deleteCertification(student, id);
        redirectAttributes.addFlashAttribute("successMessage", "Certification deleted.");
        return "redirect:/student/skills";
    }
}