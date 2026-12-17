package com.resumeanalyser.controller;

import com.resumeanalyser.service.PDFTextService;
import com.resumeanalyser.service.SkillAnalysisService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
public class ResumeController {

    private final PDFTextService pdfTextService;
    private final SkillAnalysisService skillAnalysisService;

    // Constructor injection
    public ResumeController(
            PDFTextService pdfTextService,
            SkillAnalysisService skillAnalysisService) {

        this.pdfTextService = pdfTextService;
        this.skillAnalysisService = skillAnalysisService;
    }

    @PostMapping("/api/resume/analyze")
    public Map<String, Object> analyzeResume(
            @RequestParam("resume") MultipartFile resume,
            @RequestParam("jobDescription") String jobDescription)
            throws IOException {

        // Step 1: Extract resume text
        String extractedText = pdfTextService.extractText(resume);

        // Step 2: Analyze skills
        Map<String, Object> analysis =
                skillAnalysisService.analyzeSkills(
                        extractedText, jobDescription);

        // Step 3: Prepare response
        Map<String, Object> response = new HashMap<>();

        response.put("resumeText", extractedText);
        response.put("analysis", analysis);

        return response;
    }
}