package com.cisco.gctechops.wellnesshub.services;

import com.cisco.gctechops.wellnesshub.documents.SurveyResponseDocument;
import com.cisco.gctechops.wellnesshub.models.SurveyQuestionStats;
import com.cisco.gctechops.wellnesshub.repository.SurveyResponseRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class SurveyResponseService {
    @Autowired
    SurveyResponseRepository surveyResponseRepository;

    public Optional<SurveyResponseDocument> findByDownloadToken(String downloadToken) {
        return surveyResponseRepository.findByDownloadToken(downloadToken);
    }

    public Optional<SurveyResponseDocument> findById(ObjectId id) {
        return surveyResponseRepository.findById(id);
    }

    public List<SurveyResponseDocument> findAll() {
        return surveyResponseRepository.findAll(Sort.by(Sort.Order.desc("createdAt")));
    }

    public Page<SurveyResponseDocument> getPage(PageRequest page) {
        return surveyResponseRepository.findAll(page);
    }

    public SurveyResponseDocument save(SurveyResponseDocument surveyResponseDocument) {

        return surveyResponseRepository.save(surveyResponseDocument);
    }
}
