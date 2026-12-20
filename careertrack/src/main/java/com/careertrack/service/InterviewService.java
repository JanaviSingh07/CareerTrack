package com.careertrack.service;

import com.careertrack.entity.Interview;
import com.careertrack.entity.User;
import com.careertrack.repository.InterviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class InterviewService {

    @Autowired
    private InterviewRepository interviewRepository;

    public List<Interview> getAllInterviews(User student) {
        return interviewRepository.findByStudentOrderByInterviewDateAsc(student);
    }

    public List<Interview> getUpcomingInterviews(User student) {
        return interviewRepository.findByStudentAndInterviewDateGreaterThanEqualOrderByInterviewDateAsc(student, LocalDate.now());
    }

    public List<Interview> getPastInterviews(User student) {
        return interviewRepository.findByStudentAndInterviewDateLessThanOrderByInterviewDateDesc(student, LocalDate.now());
    }

    public List<Interview> getTopUpcomingInterviews(User student) {
        return interviewRepository.findTop5ByStudentAndInterviewDateGreaterThanEqualOrderByInterviewDateAsc(student, LocalDate.now());
    }

    public Optional<Interview> getInterviewById(Long id) {
        return interviewRepository.findById(id);
    }

    public Interview saveInterview(Interview interview) {
        return interviewRepository.save(interview);
    }

    public void deleteInterview(Long id) {
        interviewRepository.deleteById(id);
    }

    public long getTotalCount(User student) {
        return interviewRepository.countByStudent(student);
    }

    public long getScheduledCount(User student) {
        return interviewRepository.countByStudentAndStatus(student, "Scheduled");
    }
}