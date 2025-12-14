package com.gaurav.resume.config;

import org.springframework.stereotype.Component;

@Component
public class ResumePromptBuilder {

    public String buildPrompt(String resumeText, String jobDescription) {

        return """
        You are an expert ATS resume writer.

        STRICT RULES:
        - Use only standard ATS headings: Summary, Skills, Experience, Education
        - Do NOT use tables, icons, columns, or graphics
        - Use bullet points only
        - Use STAR method for experience
        - Quantify impact with numbers
        - Keep resume under 2 pages
        - Use keywords from Job Description naturally
        - Return plain text only

        RESUME:
        %s

        JOB DESCRIPTION:
        %s

        TASK:
        Rewrite and optimize the resume to maximize ATS score.
        """.formatted(resumeText, jobDescription);
    }
}
