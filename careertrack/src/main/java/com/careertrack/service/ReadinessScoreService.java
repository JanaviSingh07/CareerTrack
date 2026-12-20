package com.careertrack.service;

import com.careertrack.entity.User;
import com.careertrack.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ReadinessScoreService {

    @Autowired
    private StudentService studentService;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private AptitudeResultRepository resultRepository;

    @Autowired
    private PreparationSessionRepository prepRepository;

    @Autowired
    private JobApplicationRepository appRepository;

    @Autowired
    private InterviewRepository interviewRepository;

    public static class ReadinessReport {
        private int totalScore; // 0-100
        private int profileScore; // max 20
        private int resumeScore; // max 15
        private int skillsScore; // max 20
        private int aptitudeScore; // max 25
        private int pipelineScore; // max 20
        private List<String> recommendations = new ArrayList<>();

        public int getTotalScore() { return totalScore; }
        public void setTotalScore(int totalScore) { this.totalScore = totalScore; }
        public int getProfileScore() { return profileScore; }
        public void setProfileScore(int profileScore) { this.profileScore = profileScore; }
        public int getResumeScore() { return resumeScore; }
        public void setResumeScore(int resumeScore) { this.resumeScore = resumeScore; }
        public int getSkillsScore() { return skillsScore; }
        public void setSkillsScore(int skillsScore) { this.skillsScore = skillsScore; }
        public int getAptitudeScore() { return aptitudeScore; }
        public void setAptitudeScore(int aptitudeScore) { this.aptitudeScore = aptitudeScore; }
        public int getPipelineScore() { return pipelineScore; }
        public void setPipelineScore(int pipelineScore) { this.pipelineScore = pipelineScore; }
        public List<String> getRecommendations() { return recommendations; }
        public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }
    }

    public ReadinessReport computeReadiness(User student) {
        ReadinessReport report = new ReadinessReport();

        // 1. Profile Completeness (max 20 pts)
        int profilePercent = studentService.calculateProfileCompletion(student);
        int profileScore = (int) Math.round((profilePercent / 100.0) * 20.0);
        report.setProfileScore(profileScore);
        if (profilePercent < 80) {
            report.getRecommendations().add("Complete your student profile (Roll number, Department, CGPA, and LinkedIn).");
        }

        // 2. Resume Uploaded (max 15 pts)
        boolean hasPrimaryResume = resumeRepository.findByStudentAndPrimaryResumeTrue(student).isPresent();
        int resumeScore = hasPrimaryResume ? 15 : 0;
        report.setResumeScore(resumeScore);
        if (!hasPrimaryResume) {
            report.getRecommendations().add("Upload a verified PDF resume and mark it as primary.");
        }

        // 3. Technical Skills (max 20 pts)
        long skillCount = skillRepository.countByStudent(student);
        int skillScore = (int) Math.min(skillCount * 4, 20);
        report.setSkillsScore(skillScore);
        if (skillCount < 4) {
            report.getRecommendations().add("Add at least 4 key technical skills with appropriate proficiency levels.");
        }

        // 4. Aptitude & Preparation (max 25 pts)
        Double avgAptitude = resultRepository.getAverageScorePercentage(student);
        Long studyMinutes = prepRepository.sumTotalStudyMinutes(student);
        int testScore = avgAptitude != null && avgAptitude > 0 ? (int) Math.round((avgAptitude / 100.0) * 15.0) : 0;
        int studyScore = studyMinutes != null ? (int) Math.min((studyMinutes / 60.0) * 2.5, 10) : 0;
        int totalAptitudeScore = Math.min(testScore + studyScore, 25);
        report.setAptitudeScore(totalAptitudeScore);
        if (avgAptitude == null || avgAptitude < 60) {
            report.getRecommendations().add("Take aptitude mock tests across Quantitative, Logical, and Technical DSA.");
        }
        if (studyMinutes == null || studyMinutes < 180) {
            report.getRecommendations().add("Log your daily placement practice sessions to track study consistency.");
        }

        // 5. Application & Interview Pipeline (max 20 pts)
        long appCount = appRepository.countByStudent(student);
        long interviewCount = interviewRepository.countByStudent(student);
        int pipelineScore = 0;
        if (appCount >= 1) pipelineScore += 5;
        if (appCount >= 3) pipelineScore += 5;
        if (interviewCount >= 1) pipelineScore += 10;
        report.setPipelineScore(Math.min(pipelineScore, 20));
        if (appCount < 2) {
            report.getRecommendations().add("Track more campus drives and off-campus applications.");
        }
        if (interviewCount == 0) {
            report.getRecommendations().add("Schedule or record your upcoming mock / real placement interviews.");
        }

        // Total
        int total = profileScore + resumeScore + skillScore + totalAptitudeScore + report.getPipelineScore();
        report.setTotalScore(Math.min(total, 100));

        if (report.getRecommendations().isEmpty()) {
            report.getRecommendations().add("Great job! Your profile and placement readiness are in excellent standing.");
        }

        return report;
    }
}