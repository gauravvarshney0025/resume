package com.gaurav.resume.services;

import com.gaurav.resume.dto.AtsScoreResult;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AtsScoreService {

    private static final List<String> REQUIRED_SECTIONS = List.of(
            "summary", "skills", "experience", "education"
    );

    private static final List<String> ACTION_VERBS = List.of(
            "developed", "implemented", "designed", "led",
            "improved", "optimized", "built", "managed",
            "analyzed", "delivered"
    );

    public AtsScoreResult calculateScore(String resumeText, String jobDescription) {

        int keywordScore = calculateKeywordScore(resumeText, jobDescription);
        int sectionScore = calculateSectionScore(resumeText);
        int bulletScore = calculateBulletScore(resumeText);
        int actionVerbScore = calculateActionVerbScore(resumeText);
        int lengthScore = calculateLengthScore(resumeText);

        int totalScore = keywordScore + sectionScore + bulletScore + actionVerbScore + lengthScore;

        return AtsScoreResult.builder()
                .score(Math.min(totalScore, 100))
                .keywordMatchPercent(keywordScore * 100 / 40)
                .sectionsComplete(sectionScore == 20)
                .actionVerbScore(actionVerbScore)
                .lengthScore(lengthScore)
                .build();
    }

    // ----------------- Helpers -----------------

    private int calculateKeywordScore(String resume, String jd) {
        Set<String> jdKeywords = extractKeywords(jd);
        Set<String> resumeWords = extractKeywords(resume);

        long matchCount = jdKeywords.stream()
                .filter(resumeWords::contains)
                .count();

        if (jdKeywords.isEmpty()) return 0;

        double matchPercent = (double) matchCount / jdKeywords.size();
        return (int) Math.round(matchPercent * 40);
    }

    private int calculateSectionScore(String resume) {
        String lower = resume.toLowerCase();
        long count = REQUIRED_SECTIONS.stream()
                .filter(lower::contains)
                .count();
        return (int) ((count / 4.0) * 20);
    }

    private int calculateBulletScore(String resume) {
        long bullets = resume.lines()
                .filter(line -> line.trim().startsWith("-") || line.trim().startsWith("•"))
                .count();

        if (bullets >= 15) return 15;
        if (bullets >= 8) return 10;
        if (bullets >= 4) return 5;
        return 0;
    }

    private int calculateActionVerbScore(String resume) {
        String lower = resume.toLowerCase();
        long matches = ACTION_VERBS.stream()
                .filter(lower::contains)
                .count();

        return Math.min((int) matches * 2, 15);
    }

    private int calculateLengthScore(String resume) {
        int wordCount = resume.split("\\s+").length;

        if (wordCount >= 350 && wordCount <= 700) return 10;
        if (wordCount >= 250 && wordCount < 350) return 6;
        if (wordCount > 700 && wordCount <= 900) return 6;
        return 2;
    }

    private Set<String> extractKeywords(String text) {
        return Arrays.stream(text.toLowerCase()
                        .replaceAll("[^a-z ]", "")
                        .split("\\s+"))
                .filter(w -> w.length() > 4)
                .collect(Collectors.toSet());
    }
}
