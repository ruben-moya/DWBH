package com.cisco.gctechops.wellnesshub.validators;

import com.cisco.gctechops.wellnesshub.enums.QuestionType;
import com.cisco.gctechops.wellnesshub.models.AnswersModel;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestion;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestionAnswer;
import com.cisco.gctechops.wellnesshub.services.SurveyService;
import com.cisco.gctechops.wellnesshub.utils.ValidationUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.binding.message.MessageBuilder;
import org.springframework.binding.message.MessageContext;
import org.springframework.binding.validation.ValidationContext;
import org.springframework.stereotype.Component;

import javax.swing.text.html.Option;
import java.util.Objects;
import java.util.Optional;

@Component
@Slf4j
public class ProfileQuestionAnswersValidator {
    @Autowired
    private SurveyService surveyService;


    public void validateShowProfileQuestions(AnswersModel profileQuestionAnswers, ValidationContext context) {
        log.info("Validating ProfileQuestionAnswers.");
        MessageContext messages = context.getMessageContext();


        for (int i = 0; i < profileQuestionAnswers
                .getAnswers()
                .size(); i++) {
            SurveyQuestionAnswer surveyQuestionAnswer = profileQuestionAnswers
                    .getAnswers()
                    .get(i);

            Optional<SurveyQuestion> surveyQuestion = surveyService.getProfileQuestionById(surveyQuestionAnswer
                                                                                                   .getQuestion()
                                                                                                   .id());

            if (surveyQuestion.isEmpty()) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source("answers[" + i + "].question")
                                            .defaultText("Question definition is missing.")
                                            .build());
                log.info("Question definition is missing.");
                return;
            }

            if (surveyQuestion
                    .get()
                    .getType()
                    .equals(QuestionType.FREE_TEXT)) {
                if (StringUtils.isNotBlank(surveyQuestionAnswer.getTextAnswer()) && !ValidationUtils.isFreeTextValid(surveyQuestionAnswer,
                                                                                                                     surveyQuestion
                                                                                                                             .get()
                                                                                                                             .getTextAnswerMaxLength())) {
                    messages.addMessage(new MessageBuilder()
                                                .error()
                                                .source("answers[" + i + "].textAnswer")
                                                .defaultText("Text answer Must be less than " + surveyQuestion
                                                        .get()
                                                        .getOtherMaxLength() + " characters.")
                                                .build());


                }
                return;
            }

            if (!(surveyQuestionAnswer.getOther() ^ surveyQuestionAnswer.getPreferNotToSay() ^ !surveyQuestionAnswer
                    .getSelectedOptionIds()
                    .isEmpty())) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source("answers[" + i + "].selectedOptionIds")
                                            .defaultText("Either preferNotToSay must be true, other must be selected or selectedOptionIds must be non empty.")
                                            .build());

                log.info("This question is required.");
            }
            if (ValidationUtils.moreThanOneOptionSelected(surveyQuestionAnswer)) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source("answers[" + i + "].selectedOptionIds")
                                            .defaultText("Please select only one option.")
                                            .build());

                log.info("Please select only one option.");
            }
            if (!ValidationUtils.areAllSelectedOptionsValid(surveyQuestionAnswer,
                                                            surveyQuestion.get())) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source("answers[" + i + "].selectedOptionIds")
                                            .defaultText("All selected options must be valid.")
                                            .build());

                log.info("All selected options must be valid.");
            }
            if (surveyQuestionAnswer.getOther() && !ValidationUtils.isOtherTextValid(surveyQuestionAnswer,
                                                                                     surveyQuestion
                                                                                             .get()
                                                                                             .getOtherMaxLength())) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source("answers[" + i + "].otherText")
                                            .defaultText("Other text must not be blank and must be less than " + surveyQuestion
                                                    .get()
                                                    .getOtherMaxLength() + " characters.")
                                            .build());

                log.info("Other text is required.");
            }
        }
    }
}
