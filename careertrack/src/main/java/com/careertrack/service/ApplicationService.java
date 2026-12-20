package com.careertrack.service;

import com.careertrack.entity.JobApplication;
import com.careertrack.entity.User;
import com.careertrack.repository.JobApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ApplicationService {

    @Autowired
    private JobApplicationRepository applicationRepository;

    public List<JobApplication> getApplicationsByStudent(User student) {
        return applicationRepository.findByStudentOrderByAppliedDateDesc(student);
    }

    public List<JobApplication> getRecentApplications(User student) {
        return applicationRepository.findTop5ByStudentOrderByAppliedDateDesc(student);
    }

    public List<JobApplication> getApplicationsByStatus(User student, String status) {
        return applicationRepository.findByStudentAndStatusOrderByAppliedDateDesc(student, status);
    }

    public Optional<JobApplication> getApplicationById(Long id) {
        return applicationRepository.findById(id);
    }

    public JobApplication saveApplication(JobApplication application) {
        return applicationRepository.save(application);
    }

    public void deleteApplication(Long id) {
        applicationRepository.deleteById(id);
    }

    public long getTotalApplicationsCount(User student) {
        return applicationRepository.countByStudent(student);
    }

    public long getCountByStatus(User student, String status) {
        return applicationRepository.countByStudentAndStatus(student, status);
    }

    public Map<String, Long> getStatusCounts(User student) {
        Map<String, Long> map = new LinkedHashMap<>();
        map.put("Interested", 0L);
        map.put("Applied", 0L);
        map.put("Online Assessment", 0L);
        map.put("Interview", 0L);
        map.put("Offer Received", 0L);
        map.put("Rejected", 0L);

        List<Object[]> results = applicationRepository.countApplicationsByStatus(student);
        for (Object[] row : results) {
            String status = (String) row[0];
            Long count = (Long) row[1];
            if (status != null) {
                map.put(status, count);
            }
        }
        return map;
    }
}