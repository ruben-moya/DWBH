package com.cisco.gctechops.wellnesshub.models;

import com.cisco.gctechops.wellnesshub.records.ResponseOptionStats;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Getter
@Setter
@Builder
public class SurveyQuestionStats implements Serializable {
    private SurveyQuestion question;
    private long totalResponses;
    private double median;
    private String medianAsPercentageString;
    private List<ResponseOptionStats> responseOptionsStats;
    private long notApplicableCount;
    private double notApplicablePercentage;
    private long otherCount;
    private double otherPercentage;
    private SurveyQuestionAnswer userAnswer;
    private List<MatrixSubQuestionStats> matrixSubQuestionsStats;
    private String interpretation;

    public boolean hasUserAnswer() {
        return Objects.nonNull(userAnswer);
    }

    public boolean hasAnswerAnyToMatrixSubquestions() {
        return Optional
                .ofNullable(matrixSubQuestionsStats)
                .map(matrixSubQuestionStats -> matrixSubQuestionStats
                        .stream()
                        .anyMatch(MatrixSubQuestionStats::hasUserAnswer))
                .orElse(false);
    }
}
