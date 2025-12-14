package com.gaurav.resume.controllers;

import com.gaurav.resume.dto.ResumeResponse;
import com.gaurav.resume.services.ResumeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/resume")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/upload")
    public ResponseEntity<ResumeResponse> uploadResume(
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.ok(resumeService.parseAndSaveResume(file));
    }

    @PostMapping("/optimize")
    public ResponseEntity<ResumeResponse> optimizeResume(
            @RequestParam Long resumeId,
            @RequestBody String jobDescription
    ) {
        return ResponseEntity.ok(
                resumeService.optimizeResume(resumeId, jobDescription)
        );
    }

}
