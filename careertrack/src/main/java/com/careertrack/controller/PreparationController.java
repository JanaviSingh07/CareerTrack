package com.careertrack.controller;

import com.careertrack.entity.AptitudeQuestion;
import com.careertrack.entity.AptitudeResult;
import com.careertrack.entity.PreparationSession;
import com.careertrack.entity.User;
import com.careertrack.service.NotificationService;
import com.careertrack.service.QuizService;
import com.careertrack.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/student/preparation")
public class PreparationController {

    @Autowired
    private QuizService quizService;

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
    public String preparationOverview(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("sessions", quizService.getPreparationSessions(student));
        model.addAttribute("results", quizService.getResults(student));
        model.addAttribute("totalMinutes", quizService.getTotalStudyMinutes(student));
        model.addAttribute("averageScore", quizService.getAverageScore(student));
        model.addAttribute("newSession", new PreparationSession());
        return "student/preparation";
    }

    @PostMapping("/log-session")
    public String logSession(@AuthenticationPrincipal UserDetails userDetails,
                             @ModelAttribute PreparationSession session,
                             RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        session.setId(null);
        session.setStudent(student);
        quizService.logSession(session);
        redirectAttributes.addFlashAttribute("successMessage", "Practice session logged successfully!");
        return "redirect:/student/preparation";
    }

    @PostMapping("/delete-session/{id}")
    public String deleteSession(@AuthenticationPrincipal UserDetails userDetails, @PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        quizService.deleteSession(student, id);
        redirectAttributes.addFlashAttribute("successMessage", "Practice session deleted.");
        return "redirect:/student/preparation";
    }

    @GetMapping("/quiz")
    public String startQuiz(@RequestParam(value = "category", defaultValue = "QUANTITATIVE") String category,
                            Model model) {
        List<AptitudeQuestion> questions = quizService.getQuestionsByCategory(category);
        model.addAttribute("category", category);
        model.addAttribute("questions", questions);
        return "student/quiz";
    }

    @PostMapping("/quiz/submit")
    public String submitQuiz(@AuthenticationPrincipal UserDetails userDetails,
                             @RequestParam("category") String category,
                             @RequestParam(value = "timeSpentSeconds", defaultValue = "60") int timeSpent,
                             @RequestParam Map<String, String> allParams,
                             Model model) {
        User student = userService.findByEmail(userDetails.getUsername()).orElseThrow(() -> new RuntimeException("User not found"));
        Map<Long, String> answers = new HashMap<>();

        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("q_")) {
                try {
                    Long qId = Long.parseLong(entry.getKey().substring(2));
                    answers.put(qId, entry.getValue());
                } catch (NumberFormatException ignored) {}
            }
        }

        AptitudeResult result = quizService.evaluateAndSaveQuiz(student, category, answers, timeSpent);
        List<AptitudeQuestion> questions = quizService.getQuestionsByCategory(category);

        model.addAttribute("result", result);
        model.addAttribute("questions", questions);
        model.addAttribute("userAnswers", answers);

        return "student/quiz-result";
    }
}