package com.cisco.gctechops.wellnesshub.validators;


import com.cisco.gctechops.wellnesshub.enums.QuestionType;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestion;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestionAnswer;
import com.cisco.gctechops.wellnesshub.services.SurveyService;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.binding.message.MessageBuilder;
import org.springframework.binding.message.MessageContext;
import org.springframework.binding.validation.ValidationContext;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class SurveyQuestionAnswerValidator {

    @Autowired
    SurveyService surveyService;

    public void validateShowQuestion(SurveyQuestionAnswer surveyQuestionAnswer, ValidationContext context) {
        log.info("Validating SurveyQuestionAnswer.");
        MessageContext messages = context.getMessageContext();
        Optional<SurveyQuestion> surveyQuestion = surveyService.getSurveyQuestionById(surveyQuestionAnswer
                                                                                              .getQuestion()
                                                                                              .id());

        if (surveyQuestion.isEmpty()) {
            messages.addMessage(new MessageBuilder()
                                        .error()
                                        .source("question")
                                        .defaultText("Question definition is missing.")
                                        .build());
            log.info("Question definition is missing.");
            return;
        }

        QuestionType questionType = surveyQuestion
                .get()
                .getType();

        if (!questionType.equals(QuestionType.SINGLE_CHOICE_MATRIX)) {
            if (!(surveyQuestionAnswer.getPreferNotToSay() ^ surveyQuestionAnswer.getNotApplicable() ^ !surveyQuestionAnswer
                    .getSelectedOptionIds()
                    .isEmpty())) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source("selectedOptionIds")
                                            .defaultText("Either preferNotToSay, notApplicable must be true or selectedOptionIds must be non empty.")
                                            .build());

                log.info("Either preferNotToSay, notApplicable must be true or selectedOptionIds must be empty.");
            } else if (surveyQuestionAnswer.getOther() && Strings.isBlank(surveyQuestionAnswer.getOtherText())) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source("otherText")
                                            .defaultText("otherText must be provided when other is true.")
                                            .build());

                log.info("otherText must be provided when other is true.");
            } else if (!Strings.isBlank(surveyQuestionAnswer.getOtherText()) && !surveyQuestionAnswer.getOther()) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source("otherText")
                                            .defaultText("otherText must be empty when other is false.")
                                            .build());

                log.info("otherText must be empty when other is false.");
            }
        }

        if (!surveyQuestionAnswer.getNotApplicable() && !surveyQuestionAnswer.getPreferNotToSay()) {
            QuestionChoiceValidator.validateQuestionChoice(surveyQuestionAnswer,
                                                           surveyQuestion.get(),
                                                           context);
        }
    }
}