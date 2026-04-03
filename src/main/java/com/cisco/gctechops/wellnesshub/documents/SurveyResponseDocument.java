package com.cisco.gctechops.wellnesshub.documents;

import com.cisco.gctechops.wellnesshub.enums.QuestionArea;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestionAnswer;
import com.cisco.gctechops.wellnesshub.records.ResponseMetadata;
import com.cisco.gctechops.wellnesshub.utils.CsvUtils;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

@Getter
@Setter
@Document(collection = "survey_responses")
@CompoundIndexes({
        @CompoundIndex(def = "{'downloadToken': 1}", name = "downloadToken_1"),
        @CompoundIndex(def = "{'answers.question.area': 1, 'answers.question.type': 1}", name = "answers_question_area_and_type_1"),
        @CompoundIndex(def = "{'answers.question.area': 1, 'answers.question.includeNotApplicable': 1, 'answers.notApplicable': 1}", name = "answers_question_area_not_applicable_1"),
        @CompoundIndex(def = "{'answers.question.area': 1, 'answers.question.includeOther': 1, 'answers.other': 1}", name = "answers_question_area_and_other_1"),

})
public class SurveyResponseDocument implements Serializable {
    @MongoId
    private ObjectId id;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private long timeToComplete;
    private String downloadToken;
    private ResponseMetadata metadata;
    private boolean filledOutHoneypotField;

    @Valid
    private List<SurveyQuestionAnswer> answers;

    public SurveyResponseDocument() {
        this.answers = new ArrayList<>();
        this.createdAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    public List<SurveyQuestionAnswer> getSurveyAnswers() {
        return answers
                .stream()
                .filter(answer -> answer
                        .getQuestion()
                        .area()
                        .equals(QuestionArea.SURVEY))
                .collect(Collectors.toList());
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
        this.timeToComplete = updatedAt.toEpochSecond(ZoneOffset.UTC) - createdAt.toEpochSecond(ZoneOffset.UTC);
    }

    public Map<String, String> toCsvRecord() {
        Map<String, String> record = new LinkedHashMap<>();
        record.put("id",
                   id.toString());
        record.put("timeToComplete",
                   CsvUtils.toString(timeToComplete));
        record.put("createdAt",
                   CsvUtils.toString(createdAt));
        record.put("updatedAt",
                   CsvUtils.toString(updatedAt));
        for (SurveyQuestionAnswer answer : answers) {
            record.putAll(answer.toCsvRecord());
        }
        return record;
    }
}
