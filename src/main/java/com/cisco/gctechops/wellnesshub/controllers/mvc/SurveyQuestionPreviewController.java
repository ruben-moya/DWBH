package com.cisco.gctechops.wellnesshub.controllers.mvc;

import com.cisco.gctechops.wellnesshub.models.AnswersModel;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestion;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestionAnswer;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestionsModel;
import com.cisco.gctechops.wellnesshub.services.SurveyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

@Controller()
@ResponseStatus(code = HttpStatus.OK)
@RequestMapping({
        "/admin"
})
@RequiredArgsConstructor
@Slf4j
public class SurveyQuestionPreviewController {
    @Autowired
    private SurveyService surveyService;

    @GetMapping({
            "/survey-question-preview/{questionId}"
    })
    public String surveyQuestion(@PathVariable("questionId") String questionId, Model model) {
        log.info("surveyQuestion() called with: questionId = [{}]",
                 questionId);
        SurveyQuestionsModel surveyQuestionsModel = this.surveyService.getSurveyQuestionsModel();
        surveyQuestionsModel.setCurrentQuestionById(questionId);
        model.addAttribute("surveyQuestionsModel",
                           surveyQuestionsModel);

        SurveyQuestionAnswer surveyQuestionAnswer = new SurveyQuestionAnswer(surveyQuestionsModel
                                                                                     .getCurrentQuestion()
                                                                                     .toRecord());
        model.addAttribute("surveyQuestionAnswer",
                           surveyQuestionAnswer);

        model.addAttribute("flowExecutionUrl",
                           "/#");

        return "survey/question";
    }

    @GetMapping({
            "/profile-questions-preview"
    })
    public String profileQuestions(Model model) {
        log.info("profileQuestions() called");
        SurveyQuestionsModel surveyQuestionsModel = this.surveyService.getSurveyQuestionsModel();
        model.addAttribute("surveyQuestionsModel",
                           surveyQuestionsModel);
        List<SurveyQuestion> profileQuestions = this.surveyService.getProfileQuestions();
        model.addAttribute("profileQuestions",
                           profileQuestions);

        model.addAttribute("profileQuestionAnswers",
                           new AnswersModel(profileQuestions));

        model.addAttribute("flowExecutionUrl",
                           "/#");

        return "survey/profile";
    }
}
