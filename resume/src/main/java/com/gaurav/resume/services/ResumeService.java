package com.gaurav.resume.services;

import com.gaurav.resume.config.ResumePromptBuilder;
import com.gaurav.resume.dto.AtsScoreResult;
import com.gaurav.resume.entity.Resume;
import com.gaurav.resume.repository.ResumeRepository;
import com.gaurav.resume.dto.ResumeResponse;
import lombok.RequiredArgsConstructor;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final OpenAiResumeService openAiResumeService;
    private final ResumePromptBuilder promptBuilder;
    private final AtsScoreService atsScoreService;

    public ResumeResponse parseAndSaveResume(MultipartFile file) {

        validateFile(file);

        try (InputStream inputStream = file.getInputStream()) {

            Tika tika = new Tika();
            String extractedText = tika.parseToString(inputStream);
            extractedText = cleanText(extractedText);

            Resume resume = Resume.builder()
                    .fileName(file.getOriginalFilename())
                    .originalText(extractedText)
                    .wordCount(extractedText.split("\\s+").length)
                    .createdAt(LocalDateTime.now())
                    .build();

            Resume savedResume = resumeRepository.save(resume);

            return ResumeResponse.builder()
                    .resumeId(savedResume.getId())
                    .fileName(savedResume.getFileName())
                    .content(savedResume.getOriginalText())
                    .wordCount(savedResume.getWordCount())
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Resume parsing failed", e);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        String filename = file.getOriginalFilename();
        if (filename == null ||
                !(filename.endsWith(".pdf") ||
                        filename.endsWith(".doc") ||
                        filename.endsWith(".docx"))) {
            throw new IllegalArgumentException("Only PDF, DOC, DOCX allowed");
        }
    }

    private String cleanText(String text) {
        return text.replaceAll("\\s+", " ")
                .replaceAll("[^\\x00-\\x7F]", "")
                .trim();
    }

    public ResumeResponse optimizeResume(Long resumeId, String jobDescription) {

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new RuntimeException("Resume not found"));

        String prompt = promptBuilder.buildPrompt(
                resume.getOriginalText(),
                jobDescription
        );

        String optimizedText = openAiResumeService.generateOptimizedResume(prompt);

        AtsScoreResult scoreResult =
                atsScoreService.calculateScore(optimizedText, jobDescription);

        resume.setOptimizedText(optimizedText);
        resume.setAtsScore(scoreResult.getScore());

        resumeRepository.save(resume);

        return ResumeResponse.builder()
                .resumeId(resume.getId())
                .content(optimizedText)
                .wordCount(optimizedText.split("\\s+").length)
                .atsScore(scoreResult.getScore())
                .build();
    }
}

