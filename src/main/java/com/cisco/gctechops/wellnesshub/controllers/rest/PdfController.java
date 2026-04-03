package com.cisco.gctechops.wellnesshub.controllers.rest;

import com.cisco.gctechops.wellnesshub.documents.SurveyResponseDocument;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestionStats;
import com.cisco.gctechops.wellnesshub.services.PdfGenerationService;
import com.cisco.gctechops.wellnesshub.services.SurveyResponseService;
import com.cisco.gctechops.wellnesshub.services.SurveyResponseStatsService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/pdf")
@RateLimiter(name = "RestApiLimiter")
public class PdfController {

    @Autowired
    private PdfGenerationService pdfGenerationService;

    @Autowired
    private SurveyResponseService surveyResponseService;

    @Autowired
    SurveyResponseStatsService surveyResponseStatsService;

    @GetMapping(value = "/download", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public @ResponseBody byte[] downloadPdf(HttpServletResponse response, Model model, @RequestParam("token") String token, HttpSession session) {

        String downloadToken = (String) session.getAttribute("downloadToken");

        SurveyResponseDocument surveyResponseDocument = surveyResponseService
                .findByDownloadToken(token)
                .orElse(null);

        List<SurveyQuestionStats> surveyQuestionStats = surveyResponseStatsService.getSurveyQuestionStats(surveyResponseDocument);


        if (Objects.isNull(downloadToken) || !downloadToken.equals(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return null;
        }

        if (Objects.isNull(surveyResponseDocument)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }

        return generatePdfAttachmentResponse(response,
                                             model,
                                             surveyQuestionStats);
    }

    @GetMapping(value = "/download-preview/{responseId}", produces = MediaType.APPLICATION_PDF_VALUE)
    public @ResponseBody byte[] downloadPdfPreview(HttpServletResponse response, Model model, @PathVariable("responseId") ObjectId responseId) {


        SurveyResponseDocument surveyResponseDocument = surveyResponseService
                .findById(responseId)
                .orElse(null);

        List<SurveyQuestionStats> surveyQuestionStats = surveyResponseStatsService.getSurveyQuestionStats(surveyResponseDocument);

        if (Objects.isNull(surveyResponseDocument)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }

        return generatePdfAttachmentResponse(response,
                                             model,
                                             surveyQuestionStats);
    }

    private byte[] generatePdfAttachmentResponse(HttpServletResponse response, Model model, List<SurveyQuestionStats> surveyQuestionStats) {
        response.setHeader("Content-Disposition",
                           "attachment; filename=" + pdfGenerationService.createFileName());

        model.addAttribute("surveyQuestionStats",
                           surveyQuestionStats);

        pdfGenerationService.addBase64ImagesToModel(model);
        pdfGenerationService.addCssToModel(model);

        // Generate the PDF and return as byte array
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        pdfGenerationService.generatePdfFromTemplate("pdf-survey-results",
                                                     model,
                                                     byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
    }
}

