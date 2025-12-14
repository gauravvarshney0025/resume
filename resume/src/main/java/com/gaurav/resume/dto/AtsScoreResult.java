package com.gaurav.resume.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AtsScoreResult {

    private int score;
    private int keywordMatchPercent;
    private boolean sectionsComplete;
    private int actionVerbScore;
    private int lengthScore;
}
