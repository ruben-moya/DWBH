package com.cisco.gctechops.wellnesshub.controllers.mvc;

import com.cisco.gctechops.wellnesshub.documents.SurveyResponseDocument;
import com.cisco.gctechops.wellnesshub.services.BotDetectionService;
import com.cisco.gctechops.wellnesshub.services.SurveyResponseService;
import com.cisco.gctechops.wellnesshub.services.SurveyResponseStatsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

@Controller()
@RequiredArgsConstructor
@Slf4j
public class SurveyResultsPageController {
    @Autowired
    private SurveyResponseStatsService surveyResponseStatsService;

    @Autowired
    private SurveyResponseService surveyResponseService;

    @Autowired
    private BotDetectionService botDetectionService;

    @GetMapping({
            "/admin/survey-results-list"
    })
    public String surveyResultsList(Model model) {
        PageRequest pageRequest = PageRequest
                .of(0,
                    200)
                .withSort(Sort.by(Sort.Order.desc("createdAt")));

        List<SurveyResponseDocument> surveyResponseDocuments = this.surveyResponseService
                .getPage(pageRequest)
                .getContent();
        model.addAttribute("surveyResponseDocuments",
                           surveyResponseDocuments);

        model.addAttribute("submittedByBot",
                           surveyResponseDocuments
                                   .stream()
                                   .map(surveyResponseDocument -> botDetectionService.isSubmittedByBot(surveyResponseDocument))
                                   .toArray());

        return "survey-results-list";
    }


    @GetMapping({

            "/admin/survey-results/{responseId}"
    })
    public String surveyResults(@PathVariable("responseId") ObjectId responseId, Model model) {
        Optional<SurveyResponseDocument> surveyResponseDocument = this.surveyResponseService.findById(responseId);
        model.addAttribute("responseId",
                           responseId);
        model.addAttribute("surveyQuestionStats",
                           this.surveyResponseStatsService.getSurveyQuestionStats(surveyResponseDocument.orElse(null)));

        return "survey-results";
    }


    @GetMapping({
            "/survey-results"
    })
    public String surveyResults(Model model, @SessionAttribute("surveyResponseDocumentId") Optional<String> surveyResponseDocumentId,
                                @SessionAttribute("downloadToken") Optional<String> downloadToken, HttpServletRequest request) {
        if (surveyResponseDocumentId.isEmpty() || downloadToken.isEmpty()) {
            log.info("Redirecting to survey-intro page");
            return "redirect:/survey-intro";
        }

        Optional<SurveyResponseDocument> surveyResponseDocument = this.surveyResponseService.findById(new ObjectId(surveyResponseDocumentId.get()));
        model.addAttribute("surveyQuestionStats",
                           this.surveyResponseStatsService.getSurveyQuestionStats(surveyResponseDocument.orElse(null)));
        model.addAttribute("downloadToken",
                           downloadToken.get());
        model.addAttribute("sessionId",
                           Optional
                                   .ofNullable(request.getSession(false))
                                   .map(HttpSession::getId)
                                   .orElse(null));
        return "survey/results";
    }
}
