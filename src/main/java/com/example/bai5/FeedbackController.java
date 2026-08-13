package com.example.bai5;

import com.example.bai5.service.FeedbackAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FeedbackController {

    private final FeedbackAnalysisService feedbackAnalysisService;

    @Autowired
    public FeedbackController(FeedbackAnalysisService feedbackAnalysisService) {
        this.feedbackAnalysisService = feedbackAnalysisService;
    }

    @GetMapping("/feedback/analyze")
    public String analyze(@RequestParam String text) {
        return feedbackAnalysisService.analyzeFeedback(text);
    }
}