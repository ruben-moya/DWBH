package com.cisco.gctechops.wellnesshub.validators;

import com.cisco.gctechops.wellnesshub.enums.QuestionType;
import com.cisco.gctechops.wellnesshub.models.MatrixSubQuestionAnswer;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestion;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestionAnswer;
import com.cisco.gctechops.wellnesshub.utils.ValidationUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.binding.message.MessageBuilder;
import org.springframework.binding.message.MessageContext;
import org.springframework.binding.validation.ValidationContext;

import java.util.Objects;


@Slf4j

public class QuestionChoiceValidator {
    public static void validateQuestionChoice(SurveyQuestionAnswer surveyQuestionAnswer, SurveyQuestion surveyQuestion, ValidationContext context) {
        log.info("Validating SurveyQuestionAnswer.");
        MessageContext messages = context.getMessageContext();

        if (Objects.isNull(surveyQuestionAnswer) || Objects.isNull(surveyQuestionAnswer.getQuestion())) {
            messages.addMessage(new MessageBuilder()
                                        .error()
                                        .source("question")
                                        .defaultText("Question is required.")
                                        .build());
            log.info("Question is required.");
            return;
        }

        QuestionType questionType = surveyQuestion.getType();

        if (questionType.equals(QuestionType.SINGLE_CHOICE_MATRIX)) {
            for (int i = 0; i < surveyQuestionAnswer
                    .getMatrixSubQuestionAnswers()
                    .size(); i++) {
                MatrixSubQuestionAnswer matrixSubQuestionAnswer = surveyQuestionAnswer
                        .getMatrixSubQuestionAnswers()
                        .get(i);
                MatrixSubQuestionAnswerValidator.validate(matrixSubQuestionAnswer,
                                                          i,
                                                          surveyQuestion,
                                                          context);
            }
        }

        if (questionType.equals(QuestionType.MULTIPLE_CHOICE) || questionType.equals(QuestionType.SINGLE_CHOICE)) {
            boolean allOptionsAreValid = ValidationUtils.areAllSelectedOptionsValid(surveyQuestionAnswer,
                                                                                    surveyQuestion);

            if (!allOptionsAreValid) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source("selectedOptionIds")
                                            .defaultText("All selected options must be valid.")
                                            .build());
                log.info("All selected options must be valid.");
            }
        }

        if (questionType.equals(QuestionType.CHOICE_ORDERING)) {
            if (!ValidationUtils.areAllOptionsSelected(surveyQuestionAnswer,
                                                       surveyQuestion)) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source("selectedOptionIds")
                                            .defaultText("All options must be selected.")
                                            .build());
                log.info("All options must be selected.");
            }

            if (surveyQuestionAnswer.getOther() && !ValidationUtils.isOtherTextValid(surveyQuestionAnswer,
                                                                                     surveyQuestion.getOtherMaxLength())) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source("otherText")
                                            .defaultText("Other text must not be blank and must be less than " + surveyQuestion.getOtherMaxLength() + " characters.")
                                            .build());
                log.info("Other text is required.");
            }
        }

        if (questionType.equals(QuestionType.SINGLE_CHOICE)) {
            if (ValidationUtils.moreThanOneOptionSelected(surveyQuestionAnswer)) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source("selectedOptionIds")
                                            .defaultText("Exactly one option must be selected.")
                                            .build());
                log.info("Exactly one option must be selected.");
            }
        }

    }
}
