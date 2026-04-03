package com.cisco.gctechops.wellnesshub.models;

import com.cisco.gctechops.wellnesshub.utils.CsvUtils;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

@Getter
@Setter
public class MatrixSubQuestionAnswer implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String parentQuestionId;
    private MatrixSubQuestion.MatrixSubQuestionRecord question;

    @Getter
    @Setter
    private Boolean preferNotToSay = Boolean.FALSE;

    @Valid
    @NonNull
    private List<String> selectedOptionIds;


    public MatrixSubQuestionAnswer(@NonNull String parentQuestionId, @NonNull MatrixSubQuestion.MatrixSubQuestionRecord question) {
        this.parentQuestionId = parentQuestionId;
        this.question = question;
        this.selectedOptionIds = new ArrayList<>();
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

    public Map<String, String> toCsvRecord() {
        Map<String, String> record = new LinkedHashMap<>();
        String prefix = parentQuestionId + "." + question.id();
        record.put(prefix + "question",
                   question.questionEn());
        record.put(prefix + "selectedOptionIds",
                   String.join(",",
                               selectedOptionIds));
        record.put(prefix + "preferNotToSay",
                   CsvUtils.toString(preferNotToSay));

        return record;
    }
}
