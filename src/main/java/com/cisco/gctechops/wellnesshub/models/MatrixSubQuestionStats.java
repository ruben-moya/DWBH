package com.cisco.gctechops.wellnesshub.models;

import com.cisco.gctechops.wellnesshub.records.ResponseOptionStats;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@Builder
public class MatrixSubQuestionStats implements Serializable {
    private MatrixSubQuestion question;
    private long totalResponses;
    private double median;
    private String medianAsPercentageString;
    private List<ResponseOptionStats> responseOptionsStats;
    private MatrixSubQuestionAnswer userAnswer;

    public boolean hasUserAnswer() {
        return Objects.nonNull(userAnswer);
    }
}
