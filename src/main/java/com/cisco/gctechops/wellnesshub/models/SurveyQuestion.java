package com.cisco.gctechops.wellnesshub.models;

import com.cisco.gctechops.wellnesshub.enums.QuestionArea;
import com.cisco.gctechops.wellnesshub.enums.QuestionStyle;
import com.cisco.gctechops.wellnesshub.enums.QuestionType;
import jakarta.validation.constraints.NotEmpty;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

@Getter
@Setter
@Builder
public class SurveyQuestion implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @NonNull
    private String id;

    private List<LocalizedString> question;

    @NonNull
    private QuestionType type; // Enum for SINGLE_CHOICE, MULTIPLE_CHOICE, etc.
    private QuestionStyle style; // Enum for DEFAULT, CIRCLE, etc.
    @NonNull
    QuestionArea area; // Enum for SURVEY, PROFILE

    @NonNull
    @NotEmpty
    private List<ResponseOption> responseOptions; // List of options for single and multiple choice questions
    @NonNull
    private String dimensionName;


    private List<LocalizedString> questionHint;
    private List<LocalizedString> footnote;
    private List<LocalizedString> otherOptionHint;
    private List<LocalizedString> indicatorCategory;

    private boolean calculateMedian;
    private boolean includeOther; // Flag to indicate if a free text answer is required
    private int otherMaxLength; // Maximum length of the free text answer
    private int textAnswerMaxLength; // Maximum length of the free text answer
    private boolean includePreferNotToSay; // Flag for "Prefer not to say" option
    private boolean includeNotApplicable; // Flag for "Not applicable" option
    private boolean sortResponseOptionsForLocale;
    private List<MatrixSubQuestion> matrixSubQuestions;

    public String getCssClasses() {
        ArrayList<String> cssClasses = new ArrayList<>();
        if (type.equals(QuestionType.SINGLE_CHOICE) || type.equals(QuestionType.MULTIPLE_CHOICE)) {
            cssClasses.add("choice");
        } else if (type.equals(QuestionType.CHOICE_ORDERING)) {
            cssClasses.add("ordering");
        } else if (type.equals(QuestionType.SINGLE_CHOICE_MATRIX)) {
            cssClasses.add("matrix");
        }

        if (includeOther) {
            cssClasses.add("includes-other");
        }

        if (includePreferNotToSay) {
            cssClasses.add("includes-prefer-not-to-say");
        }

        if (includeNotApplicable) {
            cssClasses.add("includes-not-applicable");
        }

        if (calculateMedian) {
            cssClasses.add("has-median");
        } else {
            cssClasses.add("no-median");
        }

        cssClasses.add("question-" + id);
        cssClasses.add("question-type-" + type
                .name()
                .toLowerCase());
        cssClasses.add("option-count-" + responseOptions.size());

        cssClasses.add("dimension-" + dimensionName.toLowerCase());

        cssClasses.add("style-" + Optional
                .ofNullable(style)
                .map(QuestionStyle::name)
                .orElse(QuestionStyle.DEFAULT.name())
                .toLowerCase());

        return String.join(" ",
                           cssClasses);
    }


    public String getQuestion() {
        return Optional
                .ofNullable(this.question)
                .flatMap(question -> question
                        .stream()
                        .filter(localizedString -> localizedString
                                .getLocale()
                                .equals(Locale.ENGLISH))
                        .findFirst()
                        .map(LocalizedString::getString))
                .orElse("");
    }

    public int getResponseOptionsCount() {
        return Optional
                .of(this.responseOptions)
                .map(List::size)
                .orElse(0);
    }

    public ResponseOption getResponseOptionById(String id) {
        return Optional
                .of(this.responseOptions)
                .flatMap(responseOptions -> responseOptions
                        .stream()
                        .filter(responseOption -> responseOption
                                .getId()
                                .equals(id))
                        .findFirst())
                .orElse(null);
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

    public String getIndicatorCategory() {
        return Optional
                .ofNullable(this.indicatorCategory)
                .flatMap(indicatorCategory -> indicatorCategory
                        .stream()
                        .filter(localizedString -> localizedString
                                .getLocale()
                                .equals(Locale.ENGLISH))
                        .findFirst()
                        .map(LocalizedString::getString))
                .orElse("");
    }

    public String getIndicatorCategory(Locale locale) {
        return Optional
                .ofNullable(this.indicatorCategory)
                .flatMap(indicatorCategory -> indicatorCategory
                        .stream()
                        .filter(localizedString -> localizedString
                                .getLocale()
                                .getLanguage()
                                .equals(locale.getLanguage()))
                        .findFirst()
                        .map(LocalizedString::getString))
                .orElse(getIndicatorCategory());
    }

    public String getQuestionHint() {
        return Optional
                .ofNullable(this.questionHint)
                .flatMap(hint -> hint
                        .stream()
                        .filter(localizedString -> localizedString
                                .getLocale()
                                .equals(Locale.ENGLISH))
                        .findFirst()
                        .map(LocalizedString::getString))
                .orElse("");
    }

    public String getQuestionHint(Locale locale) {
        return Optional
                .ofNullable(this.questionHint)
                .flatMap(hint -> hint
                        .stream()
                        .filter(localizedString -> localizedString
                                .getLocale()
                                .getLanguage()
                                .equals(locale.getLanguage()))
                        .findFirst()
                        .map(LocalizedString::getString))
                .orElse(getQuestionHint());
    }

    public String getOtherOptionHint() {
        return Optional
                .ofNullable(this.otherOptionHint)
                .flatMap(hint -> hint
                        .stream()
                        .filter(localizedString -> localizedString
                                .getLocale()
                                .equals(Locale.ENGLISH))
                        .findFirst()
                        .map(LocalizedString::getString))
                .orElse("");
    }

    public String getOtherOptionHint(Locale locale) {
        return Optional
                .ofNullable(this.otherOptionHint)
                .flatMap(hint -> hint
                        .stream()
                        .filter(localizedString -> localizedString
                                .getLocale()
                                .getLanguage()
                                .equals(locale.getLanguage()))
                        .findFirst()
                        .map(LocalizedString::getString))
                .orElse(getOtherOptionHint());
    }

    public String getFootnote() {
        return Optional
                .ofNullable(this.footnote)
                .flatMap(footnote -> footnote
                        .stream()
                        .filter(localizedString -> localizedString
                                .getLocale()
                                .equals(Locale.ENGLISH))
                        .findFirst()
                        .map(LocalizedString::getString))
                .orElse("");
    }

    public String getFootnote(Locale locale) {
        return Optional
                .ofNullable(this.footnote)
                .flatMap(footnote -> footnote
                        .stream()
                        .filter(localizedString -> localizedString
                                .getLocale()
                                .getLanguage()
                                .equals(locale.getLanguage()))
                        .findFirst()
                        .map(LocalizedString::getString))
                .orElse(getFootnote());
    }

    public SurveyQuestionRecord toRecord() {
        List<MatrixSubQuestion.MatrixSubQuestionRecord> matrixSubQuestions = Optional
                .ofNullable(this.matrixSubQuestions)
                .map(subQuestions -> subQuestions
                        .stream()
                        .map(MatrixSubQuestion::toRecord)
                        .toList())
                .orElse(null);

        return new SurveyQuestionRecord(id,
                                        type,
                                        area,
                                        getQuestion(),
                                        matrixSubQuestions);
    }

    public record SurveyQuestionRecord(String id, QuestionType type, QuestionArea area, String questionEn,
                                       List<MatrixSubQuestion.MatrixSubQuestionRecord> matrixSubquestions) implements Serializable {
    }
}
