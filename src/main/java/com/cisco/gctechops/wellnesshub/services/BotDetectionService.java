package com.cisco.gctechops.wellnesshub.services;

import com.cisco.gctechops.wellnesshub.documents.SurveyResponseDocument;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class BotDetectionService {
    @Value("${application.min-time-per-question}")
    private long minTimePerQuestion;

    public boolean isSubmittedByBot(SurveyResponseDocument surveyResponseDocument) {
        long timeToComplete = surveyResponseDocument.getTimeToComplete();
        boolean respondedTooQuickly = timeToComplete < minTimePerQuestion * surveyResponseDocument
                .getAnswers()
                .size();

        return respondedTooQuickly || surveyResponseDocument.isFilledOutHoneypotField();
    }
}
