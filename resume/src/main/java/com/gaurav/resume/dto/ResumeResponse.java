package com.gaurav.resume.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResumeResponse {

    private Long resumeId;
    private String fileName;
    private String content;
    private int wordCount;
    private Integer atsScore;

}

