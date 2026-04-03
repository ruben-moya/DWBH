package com.cisco.gctechops.wellnesshub.models;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
public class AnswersModel implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    List<SurveyQuestionAnswer> answers;

    public AnswersModel(List<SurveyQuestion> questions) {
        this.answers = questions
                .stream()
                .map(SurveyQuestion::toRecord)
                .map(SurveyQuestionAnswer::new)
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
