package com.careertrack.service;

import com.careertrack.entity.AptitudeQuestion;
import com.careertrack.entity.AptitudeResult;
import com.careertrack.entity.PreparationSession;
import com.careertrack.entity.User;
import com.careertrack.repository.AptitudeQuestionRepository;
import com.careertrack.repository.AptitudeResultRepository;
import com.careertrack.repository.PreparationSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class QuizService {

    @Autowired
    private AptitudeQuestionRepository questionRepository;

    @Autowired
    private AptitudeResultRepository resultRepository;

    @Autowired
    private PreparationSessionRepository sessionRepository;

    public List<AptitudeQuestion> getQuestionsByCategory(String category) {
        if ("ALL".equalsIgnoreCase(category)) {
            return questionRepository.findAll();
        }
        return questionRepository.findByCategory(category);
    }

    public AptitudeResult evaluateAndSaveQuiz(User student, String category, Map<Long, String> answers, int timeSpent) {
        List<AptitudeQuestion> questions = getQuestionsByCategory(category);
        int correct = 0;
        int total = questions.size();

        for (AptitudeQuestion q : questions) {
            String submitted = answers.get(q.getId());
            if (submitted != null && submitted.trim().equalsIgnoreCase(q.getCorrectOption().trim())) {
                correct++;
            }
        }

        double score = total > 0 ? (double) correct / total * 100.0 : 0.0;
        AptitudeResult result = new AptitudeResult();
        result.setStudent(student);
        result.setCategory(category);
        result.setTotalQuestions(total);
        result.setCorrectAnswers(correct);
        result.setScorePercentage(Math.round(score * 10.0) / 10.0);
        result.setTimeSpentSeconds(timeSpent);

        return resultRepository.save(result);
    }

    public List<AptitudeResult> getResults(User student) {
        return resultRepository.findByStudentOrderByCompletedAtDesc(student);
    }

    public Double getAverageScore(User student) {
        return resultRepository.getAverageScorePercentage(student);
    }

    public List<PreparationSession> getPreparationSessions(User student) {
        return sessionRepository.findByStudentOrderBySessionDateDesc(student);
    }

    public PreparationSession logSession(PreparationSession session) {
        return sessionRepository.save(session);
    }

    public void deleteSession(User student, Long id) {
        sessionRepository.findByIdAndStudent(id, student).ifPresent(sessionRepository::delete);
    }

    public Long getTotalStudyMinutes(User student) {
        return sessionRepository.sumTotalStudyMinutes(student);
    }
}