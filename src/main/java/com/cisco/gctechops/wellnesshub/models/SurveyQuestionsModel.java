package com.cisco.gctechops.wellnesshub.models;

import com.cisco.gctechops.wellnesshub.documents.SurveyResponseDocument;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@RequiredArgsConstructor
public class SurveyQuestionsModel implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final List<String> aiQuestionIdsToSkip = List.of("20");
    @Setter
    private boolean shouldSkipAIQuestions = false;

    private final List<SurveyQuestion> surveyQuestionList;

    private int currentQuestionIndex = 0;

    public SurveyQuestion getCurrentQuestion() {
        return this
                .getSurveyQuestionList()
                .get(currentQuestionIndex);
    }

    public void nextQuestion(SurveyResponseDocument surveyResponseDocument) {

        currentQuestionIndex = surveyResponseDocument
                .getSurveyAnswers()
                .size();
    }

    public void setCurrentQuestionById(String questionId) {
        currentQuestionIndex = getQuestionIndex(questionId);
    }

    public boolean hasQuestionToShow() {
        return currentQuestionIndex < this
                .getSurveyQuestionList()
                .size();
    }

    public boolean isFirstQuestion() {
        return currentQuestionIndex == 0;
    }

    public int getQuestionIndex() {
        return currentQuestionIndex;
    }

    public int getQuestionIndex(String id) {
        return this
                .getSurveyQuestionList()
                .indexOf(this
                                 .getSurveyQuestionList()
                                 .stream()
                                 .filter(question -> question
                                         .getId()
                                         .equals(id))
                                 .findFirst()
                                 .orElse(null));
    }

    public String getQuestionType() {
        return this
                .getSurveyQuestionList()
                .get(currentQuestionIndex)
                .getType()
                .toString();
    }

    public long size() {
        return this
                .getSurveyQuestionList()
                .size();
    }

    public List<SurveyQuestion> getSurveyQuestionList() {
        return this.shouldSkipAIQuestions ? this.surveyQuestionList
                .stream()
                .filter(question -> !aiQuestionIdsToSkip.contains(question.getId()))
                .toList() : this.surveyQuestionList;
    }
}
