package com.cisco.gctechops.wellnesshub.models;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Builder
@Getter
@Setter
public class MatrixSubQuestion implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @NonNull
    private String id;

    private List<LocalizedString> question;

    public String getQuestion() {
        return Optional
                .ofNullable(question)
                .flatMap(question -> question
                        .stream()
                        .filter(localizedString -> localizedString
                                .getLocale()
                                .equals(Locale.ENGLISH))
                        .findFirst()
                        .map(LocalizedString::getString))
                .orElse("");

    }

    public String getQuestion(Locale locale) {
        return Optional
                .ofNullable(this.question)
                .flatMap(question -> question
                        .stream()
                        .filter(localizedString -> localizedString
                                .getLocale()
                                .getLanguage()
                                .equals(locale.getLanguage()))
                        .findFirst()
                        .map(LocalizedString::getString))
                .orElse(getQuestion());
    }

    public MatrixSubQuestionRecord toRecord() {
        return new MatrixSubQuestionRecord(id,
                                           getQuestion());
    }

    public record MatrixSubQuestionRecord(String id, String questionEn) implements Serializable {
    }
}
