package com.careertrack.service;

import com.careertrack.entity.ResumeDocument;
import com.careertrack.entity.User;
import com.careertrack.repository.ResumeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ResumeService {

    @Autowired
    private ResumeRepository resumeRepository;

    @Value("${careertrack.upload.dir:./uploads/resumes/}")
    private String uploadDir;

    public List<ResumeDocument> getResumesByStudent(User student) {
        return resumeRepository.findByStudentOrderByUploadedAtDesc(student);
    }

    public Optional<ResumeDocument> getPrimaryResume(User student) {
        return resumeRepository.findByStudentAndPrimaryResumeTrue(student);
    }

    public Optional<ResumeDocument> getResumeById(Long id) {
        return resumeRepository.findById(id);
    }

    @Transactional
    public ResumeDocument uploadResume(User student, MultipartFile file, String description, String versionTag, boolean makePrimary) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Cannot upload empty file");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF resumes are supported");
        }
        byte[] signature = new byte[5];
        try (java.io.InputStream input = file.getInputStream()) {
            int read = input.read(signature);
            if (read != 5 || signature[0] != '%' || signature[1] != 'P' || signature[2] != 'D' || signature[3] != 'F' || signature[4] != '-') {
                throw new IllegalArgumentException("The uploaded file is not a valid PDF document");
            }
        }

        File folder = new File(uploadDir);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Unable to create resume storage directory");
        }

        String uniqueFileName = UUID.randomUUID().toString() + "_" + originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path targetPath = Paths.get(uploadDir).resolve(uniqueFileName);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        if (makePrimary) {
            clearPrimaryResume(student);
        }

        // If it's the first resume, make it primary automatically
        boolean isFirst = resumeRepository.countByStudent(student) == 0;

        ResumeDocument doc = new ResumeDocument();
        doc.setStudent(student);
        doc.setFileName(uniqueFileName);
        doc.setOriginalFileName(originalName);
        doc.setStoredFilePath(targetPath.toAbsolutePath().toString());
        doc.setFileSize(file.getSize());
        doc.setFileType("application/pdf");
        doc.setDescription(description != null && !description.isEmpty() ? description : "Resume");
        doc.setVersionTag(versionTag != null && !versionTag.isEmpty() ? versionTag : "v1.0");
        doc.setPrimaryResume(makePrimary || isFirst);

        return resumeRepository.save(doc);
    }

    @Transactional
    public void setAsPrimary(User student, Long resumeId) {
        clearPrimaryResume(student);
        Optional<ResumeDocument> opt = resumeRepository.findById(resumeId);
        if (opt.isPresent() && opt.get().getStudent().getId().equals(student.getId())) {
            ResumeDocument r = opt.get();
            r.setPrimaryResume(true);
            resumeRepository.save(r);
        }
    }

    @Transactional
    public void deleteResume(User student, Long resumeId) {
        Optional<ResumeDocument> opt = resumeRepository.findById(resumeId);
        if (opt.isPresent() && opt.get().getStudent().getId().equals(student.getId())) {
            ResumeDocument r = opt.get();
            try {
                Path path = Paths.get(r.getStoredFilePath());
                Files.deleteIfExists(path);
            } catch (Exception ignored) {}
            resumeRepository.delete(r);
        }
    }

    private void clearPrimaryResume(User student) {
        List<ResumeDocument> all = resumeRepository.findByStudentOrderByUploadedAtDesc(student);
        for (ResumeDocument r : all) {
            if (r.isPrimaryResume()) {
                r.setPrimaryResume(false);
                resumeRepository.save(r);
            }
        }
    }
}