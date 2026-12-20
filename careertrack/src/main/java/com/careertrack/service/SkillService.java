package com.careertrack.service;

import com.careertrack.entity.Certification;
import com.careertrack.entity.Skill;
import com.careertrack.entity.User;
import com.careertrack.repository.CertificationRepository;
import com.careertrack.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SkillService {

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private CertificationRepository certificationRepository;

    public List<Skill> getSkills(User student) {
        return skillRepository.findByStudentOrderByCategoryAsc(student);
    }

    public Skill saveSkill(Skill skill) {
        return skillRepository.save(skill);
    }

    public void deleteSkill(User student, Long id) {
        skillRepository.findByIdAndStudent(id, student).ifPresent(skillRepository::delete);
    }

    public List<Certification> getCertifications(User student) {
        return certificationRepository.findByStudentOrderByIssueDateDesc(student);
    }

    public Certification saveCertification(Certification cert) {
        return certificationRepository.save(cert);
    }

    public void deleteCertification(User student, Long id) {
        certificationRepository.findByIdAndStudent(id, student).ifPresent(certificationRepository::delete);
    }

    public long getSkillsCount(User student) {
        return skillRepository.countByStudent(student);
    }

    public long getCertificationsCount(User student) {
        return certificationRepository.countByStudent(student);
    }
}