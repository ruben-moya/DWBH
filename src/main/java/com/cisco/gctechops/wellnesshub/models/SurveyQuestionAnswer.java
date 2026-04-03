package com.cisco.gctechops.wellnesshub.models;

import com.cisco.gctechops.wellnesshub.enums.QuestionType;
import com.cisco.gctechops.wellnesshub.utils.CsvUtils;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

@Valid
@Getter
@Setter
public class SurveyQuestionAnswer implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private SurveyQuestion.SurveyQuestionRecord question;

    @Valid
    private List<String> selectedOptionIds;

    private String textAnswer;

    private String first_name; // honeypot field

    @Valid
    private List<MatrixSubQuestionAnswer> matrixSubQuestionAnswers;

    private Boolean preferNotToSay = Boolean.FALSE;

    private Boolean notApplicable = Boolean.FALSE;

    private Boolean other = Boolean.FALSE;

    private String otherText; // For free text input

    private LocalDateTime createdAt;
    private LocalDateTime submittedAt;
    private long timeToAnswer;


    public SurveyQuestionAnswer(@NonNull SurveyQuestion.SurveyQuestionRecord question) {
        this.question = question;
        this.selectedOptionIds = new ArrayList<>();
        this.createdAt = LocalDateTime.now(ZoneOffset.UTC);

        if (question
                .type()
                .equals(QuestionType.SINGLE_CHOICE_MATRIX)) {
            this.matrixSubQuestionAnswers = new ArrayList<>();
            for (MatrixSubQuestion.MatrixSubQuestionRecord matrixSubQuestion : question.matrixSubquestions()) {
                matrixSubQuestionAnswers.add(new MatrixSubQuestionAnswer(question.id(),
                                                                         matrixSubQuestion));
            }
        }
    }

    public void setSelectedOptionIds(List<String> selectedOptionIds) {
        this.selectedOptionIds = Objects.nonNull(selectedOptionIds) ? selectedOptionIds : new ArrayList<>();
    }

    public String getSelectedOptionId() {
        return this.selectedOptionIds
                .stream()
                .findFirst()
                .orElse(null);
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
        this.timeToAnswer = submittedAt.toEpochSecond(ZoneOffset.UTC) - createdAt.toEpochSecond(ZoneOffset.UTC);
    }

    public Map<String, String> toCsvRecord() {
        Map<String, String> record = new LinkedHashMap<>();
        String prefix = question.id() + ".";
        record.put(prefix + "question",
                   question.questionEn());
        record.put(prefix + "type",
                   CsvUtils.toString(question.type()));
        record.put(prefix + "selectedOptionIds",
                   String.join(",",
                               selectedOptionIds));
        record.put(prefix + "textAnswer",
                   textAnswer);
        record.put(prefix + "preferNotToSay",
                   CsvUtils.toString(preferNotToSay));
        record.put(prefix + "notApplicable",
                   CsvUtils.toString(notApplicable));
        record.put(prefix + "other",
                   CsvUtils.toString(other));
        record.put(prefix + "otherText",
                   otherText);
        record.put(prefix + "createdAt",
                   createdAt.toString());
        record.put(prefix + "submittedAt",
                   CsvUtils.toString(submittedAt));

        record.put(prefix + "timeToAnswer",
                   CsvUtils.toString(timeToAnswer));


        if (Objects.nonNull(matrixSubQuestionAnswers)) {
            for (MatrixSubQuestionAnswer matrixSubQuestionAnswer : matrixSubQuestionAnswers) {
                record.putAll(matrixSubQuestionAnswer.toCsvRecord());
            }
        }
        return record;
    }

    public boolean hasHoneypotFieldValue() {
        return Objects.nonNull(first_name) && !first_name.isBlank();
    }
}
