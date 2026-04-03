package com.cisco.gctechops.wellnesshub.utils;

import com.cisco.gctechops.wellnesshub.models.MatrixSubQuestionAnswer;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestion;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestionAnswer;
import org.apache.commons.lang3.StringUtils;

public class ValidationUtils {
    public static boolean areAllSelectedOptionsValid(SurveyQuestionAnswer surveyQuestionAnswer, SurveyQuestion surveyQuestion) {
        return surveyQuestionAnswer
                .getSelectedOptionIds()
                .stream()
                .allMatch(selectedOptionId -> surveyQuestion
                        .getResponseOptions()
                        .stream()
                        .anyMatch(responseOption -> responseOption
                                .getId()
                                .equals(selectedOptionId)));
    }

    public static boolean areAllSelectedOptionsValid(MatrixSubQuestionAnswer matrixSubQuestionAnswer, SurveyQuestion parentSurveyQuestion) {
        return matrixSubQuestionAnswer
                .getSelectedOptionIds()
                .stream()
                .allMatch(selectedOptionId -> parentSurveyQuestion
                        .getResponseOptions()
                        .stream()
                        .anyMatch(responseOption -> responseOption
                                .getId()
                                .equals(selectedOptionId)));
    }

    public static boolean areAllOptionsSelected(SurveyQuestionAnswer surveyQuestionAnswer, SurveyQuestion surveyQuestion) {
        return surveyQuestion
                .getResponseOptions()
                .stream()
                .allMatch(responseOption -> surveyQuestionAnswer
                        .getSelectedOptionIds()
                        .contains(responseOption.getId()));
    }

    public static boolean moreThanOneOptionSelected(SurveyQuestionAnswer surveyQuestionAnswer) {
        return surveyQuestionAnswer
                .getSelectedOptionIds()
                .size() > 1;
    }

    public static boolean moreThanOneOptionSelected(MatrixSubQuestionAnswer matrixSubQuestionAnswer) {
        return matrixSubQuestionAnswer
                .getSelectedOptionIds()
                .size() > 1;
    }

    public static boolean isOtherTextValid(SurveyQuestionAnswer surveyQuestionAnswer, int maxOtherTextLength) {
        return StringUtils.isNotBlank(surveyQuestionAnswer.getOtherText()) && surveyQuestionAnswer
                .getOtherText()
                .length() <= maxOtherTextLength;
    }

    public static boolean isFreeTextValid(SurveyQuestionAnswer surveyQuestionAnswer, int maxTextAnswerLength) {
        return StringUtils.isNotBlank(surveyQuestionAnswer.getTextAnswer()) && surveyQuestionAnswer
                .getTextAnswer()
                .length() <= maxTextAnswerLength;
    }
}
