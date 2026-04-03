package com.cisco.gctechops.wellnesshub.validators;


import com.cisco.gctechops.wellnesshub.models.MatrixSubQuestionAnswer;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestion;
import com.cisco.gctechops.wellnesshub.utils.ValidationUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.binding.message.MessageBuilder;
import org.springframework.binding.message.MessageContext;
import org.springframework.binding.validation.ValidationContext;

@Slf4j
public class MatrixSubQuestionAnswerValidator {
    public static void validate(MatrixSubQuestionAnswer surveyQuestionAnswer, int index, SurveyQuestion parentQuestion, ValidationContext context) {
        log.info("Validating MatrixSubQuestionAnswer.");
        MessageContext messages = context.getMessageContext();
        String source = "matrixSubQuestionAnswers[" + index + "].selectedOptionIds";
        if (surveyQuestionAnswer.getPreferNotToSay() == !surveyQuestionAnswer
                .getSelectedOptionIds()
                .isEmpty()) {
            messages.addMessage(new MessageBuilder()
                                        .error()
                                        .source(source)
                                        .defaultText("Either preferNotToSay or selectedOptionIds must be empty.")
                                        .build());
            log.info("Either preferNotToSay or selectedOptionIds must be empty.");
            return;
        }

        if (!surveyQuestionAnswer.getPreferNotToSay()) {
            boolean allOptionsAreValid = ValidationUtils.areAllSelectedOptionsValid(surveyQuestionAnswer,
                                                                                    parentQuestion);

            if (!allOptionsAreValid) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source(source)
                                            .defaultText("All selected options must be valid.")
                                            .build());
                log.info("All selected options must be valid.");
            }

            if (ValidationUtils.moreThanOneOptionSelected(surveyQuestionAnswer)) {
                messages.addMessage(new MessageBuilder()
                                            .error()
                                            .source(source)
                                            .defaultText("Exactly one option must be selected.")
                                            .build());
                log.info("Exactly one option must be selected.");
            }
        }
    }
}

