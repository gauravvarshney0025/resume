package com.gaurav.resume.controllers;

import com.gaurav.resume.services.ResumeDownloadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/resume/download")
@RequiredArgsConstructor
public class ResumeDownloadController {

    private final ResumeDownloadService downloadService;

    // -------- PDF DOWNLOAD --------
    @GetMapping("/pdf/{resumeId}")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long resumeId) {

        byte[] pdf = downloadService.downloadPdf(resumeId);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=optimized_resume.pdf"
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    // -------- DOCX DOWNLOAD --------
    @GetMapping("/docx/{resumeId}")
    public ResponseEntity<byte[]> downloadDocx(@PathVariable Long resumeId) {

        byte[] docx = downloadService.downloadDocx(resumeId);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=optimized_resume.docx"
                )
                .contentType(
                        MediaType.parseMediaType(
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                        )
                )
                .body(docx);
    }
}
