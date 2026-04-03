package com.cisco.gctechops.wellnesshub.flows;

import com.cisco.gctechops.wellnesshub.documents.*;
import com.cisco.gctechops.wellnesshub.models.*;
import com.cisco.gctechops.wellnesshub.records.ResponseMetadata;
import com.cisco.gctechops.wellnesshub.services.SurveyResponseService;
import com.cisco.gctechops.wellnesshub.services.SurveyService;
import com.cisco.gctechops.wellnesshub.services.SurveyResponseStatsService;
import com.cisco.gctechops.wellnesshub.utils.TrafficIpAnonymizer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;

import org.springframework.stereotype.Component;
import org.springframework.webflow.core.FlowException;
import org.springframework.webflow.execution.FlowExecutionOutcome;
import org.springframework.webflow.execution.repository.BadlyFormattedFlowExecutionKeyException;
import org.springframework.webflow.execution.repository.FlowExecutionRestorationFailureException;
import org.springframework.webflow.execution.repository.NoSuchFlowExecutionException;
import org.springframework.webflow.mvc.servlet.AbstractFlowHandler;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@Slf4j
public class SurveyFlowHandler extends AbstractFlowHandler {
    @Getter
    @Value("${application.canInteractWithParentFrame}")
    private Boolean canInteractWithParentFrame;

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private SurveyResponseService surveyResponseService;

    @Autowired
    private SurveyService surveyService;

    @Autowired
    private SurveyResponseStatsService surveyResponseStatsService;

    @Autowired
    private TrafficIpAnonymizer trafficIpAnonymizer;

    @Override
    public String handleException(FlowException e, HttpServletRequest request, HttpServletResponse response) {
        log.info("Handling exception for sessionId {}: {}",
                 getSessionIdIfExists(),
                 e.getMessage());
        if (e instanceof NoSuchFlowExecutionException || e instanceof FlowExecutionRestorationFailureException || e instanceof BadlyFormattedFlowExecutionKeyException) {

            log.info("WebFlow exception {} {} {} {}",
                     e
                             .getClass()
                             .getSimpleName(),
                     Optional
                             .ofNullable(e.getCause())
                             .map(Throwable::getMessage)
                             .orElse(""),
                     Optional
                             .ofNullable(e.getCause())
                             .map(Throwable::getCause)
                             .map(Throwable::getMessage)
                             .orElse(""),
                     e.getMessage());

        } else {
            log.error("An error occurred while processing the flow.",
                      e);
        }

        String returnUrl = hasLastFlowExecutionUrl() ? "/survey-error" : "/survey-intro";

        return returnUrl + "?sessionId=" + getSessionIdIfExists();
    }

    public SurveyResponseDocument createSurveyResponseDocument() {
        String sessionId = getSessionIdOrThrow();
        log.info("Creating new SurveyResponseDocument, sessionId= {}.",
                 sessionId);
        SurveyResponseDocument surveyResponseDocument = new SurveyResponseDocument();
        LocalDateTime metadataAnchorUtc = surveyResponseDocument.getCreatedAt();
        surveyResponseDocument.setMetadata(new ResponseMetadata(
                trafficIpAnonymizer.anonymize(request.getRemoteAddr(), metadataAnchorUtc),
                trafficIpAnonymizer.anonymize(request.getHeader("X-Forwarded-For"), metadataAnchorUtc),
                request.getHeader("User-Agent"),
                LocaleContextHolder.getLocale(),
                sessionId));
        return surveyResponseService.save(surveyResponseDocument);
    }

    public void saveDataIntoSession(ObjectId surveyResponseDocumentId, String downloadToken) {
        HttpSession session = Optional
                .ofNullable(request.getSession(false))
                .orElseThrow(() -> new IllegalStateException("Session not found"));

        log.info("Saving surveyResponseDocumentId: {} and downloadToken: {} into sessionId {}",
                 surveyResponseDocumentId,
                 downloadToken,
                 session.getId());

        session.setAttribute("surveyResponseDocumentId",
                             surveyResponseDocumentId.toString());
        session.setAttribute("downloadToken",
                             downloadToken);
    }

    public SurveyQuestionsModel getSurveyQuestions() {
        return surveyService.getSurveyQuestionsModel();
    }

    public SurveyQuestionsModel getSurveyQuestions(int skip) {
        return surveyService.getSurveyQuestionsModel(skip);
    }

    public List<SurveyQuestion> getProfileQuestions() {
        return surveyService.getProfileQuestions();
    }

    public String assertSessionId() {
        if (Objects.isNull(request.getSession(false))) {
            log.info("Creating new session");
        } else {
            log.info("Session already exists");
        }

        String sessionId = request
                .getSession()
                .getId();
        log.info("Asserting session ID: {}",
                 sessionId);
        return sessionId;
    }

    private String getSessionIdOrThrow() {
        return Optional
                .ofNullable(request.getSession(false))
                .map(HttpSession::getId)
                .orElseThrow(() -> new IllegalStateException("Session not found"));
    }

    private String getSessionIdIfExists() {
        return Optional
                .ofNullable(request.getSession(false))
                .map(HttpSession::getId)
                .orElse(null);
    }

    private boolean hasLastFlowExecutionUrl() {
        return Optional
                .ofNullable(request.getSession(false))
                .map(session -> session.getAttribute("lastFlowExecutionUrl"))
                .isPresent();
    }


    public SurveyQuestionAnswer createAnswerModel(SurveyQuestion surveyQuestion) {
        log.info("Creating new SurveyQuestionAnswer for question: {}, sessionId: {}",
                 surveyQuestion.getId(),
                 getSessionIdIfExists());
        return new SurveyQuestionAnswer(surveyQuestion.toRecord());
    }

    public AnswersModel createAnswersModel(List<SurveyQuestion> surveyQuestions) {
        log.info("Creating new AnswersModel for surveyQuestions: {}, sessionId: {}",
                 surveyQuestions
                         .stream()
                         .map(SurveyQuestion::getId)
                         .toList(),
                 getSessionIdIfExists());
        return new AnswersModel(surveyQuestions);
    }


    public SurveyResponseDocument saveAnswer(SurveyResponseDocument surveyResponseDocument, SurveyQuestionAnswer surveyQuestionAnswer,
                                             SurveyQuestionsModel surveyQuestionsModel) {
        log.info("Saving SurveyQuestionAnswer for question: {}, sessionId: {}",
                 surveyQuestionAnswer
                         .getQuestion()
                         .id(),
                 getSessionIdIfExists());


        surveyResponseDocument
                .getAnswers()
                .removeIf(a -> a
                        .getQuestion()
                        .id()
                        .equals(surveyQuestionAnswer
                                        .getQuestion()
                                        .id()));

        surveyQuestionAnswer.setSubmittedAt(LocalDateTime.now(ZoneOffset.UTC));

        surveyResponseDocument
                .getAnswers()
                .add(surveyQuestionAnswer);

        if (surveyQuestionAnswer
                .getQuestion()
                .id()
                .equals("18") && surveyQuestionAnswer
                .getSelectedOptionIds()
                .contains("0")) {

            surveyQuestionsModel.setShouldSkipAIQuestions(true);
        }
        if (surveyQuestionAnswer.hasHoneypotFieldValue()) {
            surveyResponseDocument.setFilledOutHoneypotField(true);
        }

        surveyResponseDocument.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));
        return surveyResponseService.save(surveyResponseDocument);
    }

    public SurveyResponseDocument saveProfileAnswers(SurveyResponseDocument surveyResponseDocument, AnswersModel answersModel, String downloadToken) {
        log.info("Saving profile answers, sessionId: {}",
                 getSessionIdIfExists());
        answersModel
                .getAnswers()
                .forEach(a -> a.setSubmittedAt(LocalDateTime.now(ZoneOffset.UTC)));

        surveyResponseDocument
                .getAnswers()
                .removeIf(a -> answersModel
                        .getAnswers()
                        .stream()
                        .map(SurveyQuestionAnswer::getQuestion)
                        .map(SurveyQuestion.SurveyQuestionRecord::id)
                        .toList()
                        .contains(a
                                          .getQuestion()
                                          .id()));
        surveyResponseDocument
                .getAnswers()
                .addAll(answersModel.getAnswers());
        surveyResponseDocument.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));
        surveyResponseDocument.setDownloadToken(downloadToken);
        return surveyResponseService.save(surveyResponseDocument);
    }

    public List<SurveyQuestionStats> getSurveyQuestionStats(SurveyResponseDocument surveyResponseDocument) {

        return surveyResponseStatsService.getSurveyQuestionStats(surveyResponseDocument);
    }

    @Override
    public String handleExecutionOutcome(FlowExecutionOutcome outcome, HttpServletRequest request, HttpServletResponse response) {
        log.info("Handling execution outcome: {}",
                 outcome);

        Optional
                .ofNullable(request.getSession(false))
                .ifPresent(session -> session.removeAttribute("lastFlowExecutionUrl"));

        return String.format("/survey-results?sessionId=%s",
                             getSessionIdIfExists());
    }
}
