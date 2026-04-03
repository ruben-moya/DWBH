package com.cisco.gctechops.wellnesshub.controllers.mvc;

import com.cisco.gctechops.wellnesshub.documents.SurveyResponseDocument;
import com.cisco.gctechops.wellnesshub.services.SurveyResponseService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Controller
public class ErrorController {
    @Autowired
    SurveyResponseService surveyResponseService;

    @RequestMapping("/error-429")
    public String handleRateLimitExceeded(HttpServletRequest request, Model model) {
        Throwable throwable = (Throwable) request.getAttribute("javax.servlet.error.exception");
        String errorMessage = (throwable != null ? throwable.getMessage() : "Unknown error");
        model.addAttribute("errorMessage",
                           errorMessage);
        return "error-429"; // Return the name of the error view
    }

    @RequestMapping("/survey-error")
    public String handleSurveyError(HttpServletRequest request, Model model) {

        Optional
                .ofNullable(request.getSession(false))
                .map(session -> (String) session.getAttribute("lastFlowExecutionUrl"))
                .ifPresent(lastFlowExecutionUrl -> model.addAttribute("lastFlowExecutionUrl",
                                                                      lastFlowExecutionUrl));

        return "survey-error"; // Return the name of the error view
    }

}
