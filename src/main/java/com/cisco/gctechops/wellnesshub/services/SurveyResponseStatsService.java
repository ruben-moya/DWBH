package com.cisco.gctechops.wellnesshub.services;

import com.cisco.gctechops.wellnesshub.documents.SurveyResponseDocument;
import com.cisco.gctechops.wellnesshub.enums.QuestionType;
import com.cisco.gctechops.wellnesshub.models.*;
import com.cisco.gctechops.wellnesshub.records.*;
import com.cisco.gctechops.wellnesshub.repository.SurveyResponseRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Stream;

@Service
@Slf4j
public class SurveyResponseStatsService {
    @Autowired
    SurveyResponseRepository surveyResponseStatsRepository;

    @Autowired
    SurveyService surveyService;

    public List<SurveyQuestionStats> getSurveyQuestionStats(SurveyResponseDocument userSurveyResponse) {
        List<NotApplicableCount> allQuestionsNotApplicableCountList = surveyResponseStatsRepository.getNotApplicableCounts();
        List<OtherCount> allQuestionsOtherCountList = surveyResponseStatsRepository.getOtherCounts();
        List<ResponseOptionCounts> allNonMatrixQuestionsResponseCountsList = surveyResponseStatsRepository.getResponseOptionCountsForNonMatrixQuestions();
        List<ResponseOptionCounts> allMatrixQuestionsResponseOptionCountsList = surveyResponseStatsRepository.getResponseOptionCountsForMatrixQuestions();
        List<ResponseOptionScores> allOrderingQuestionsResponseScoresList = surveyResponseStatsRepository.getResponseOptionScoresForOrderingQuestions();

        SurveyQuestionsModel surveyQuestionsModel = surveyService.getSurveyQuestionsModel();


        List<SurveyQuestionStats> matrixQuestionStats = surveyQuestionsModel
                .getSurveyQuestionList()
                .stream()
                .filter(surveyQuestion -> surveyQuestion
                        .getType()
                        .equals(QuestionType.SINGLE_CHOICE_MATRIX))
                .map(surveyQuestion -> {
                    List<MatrixSubQuestion> matrixSubQuestions = surveyQuestion.getMatrixSubQuestions();
                    List<MatrixSubQuestionStats> matrixSubQuestionStats = matrixSubQuestions
                            .stream()
                            .map(matrixSubQuestion -> processMatrixSubQuestion(surveyQuestion,
                                                                               matrixSubQuestion,
                                                                               allMatrixQuestionsResponseOptionCountsList))
                            .peek(matrixSubQuestionStat -> addUserAnswerToMatrixQuestion(matrixSubQuestionStat,
                                                                                         surveyQuestion,
                                                                                         userSurveyResponse))
                            .toList();

                    SurveyQuestionStats.SurveyQuestionStatsBuilder surveyQuestionStatsBuilder = SurveyQuestionStats
                            .builder()
                            .question(surveyQuestion);

                    return surveyQuestionStatsBuilder
                            .matrixSubQuestionsStats(matrixSubQuestionStats)
                            .build();
                })
                .toList();

        List<SurveyQuestionStats> nonMatrixQuestionStats = surveyQuestionsModel
                .getSurveyQuestionList()
                .stream()
                .filter(surveyQuestion -> !surveyQuestion
                        .getType()
                        .equals(QuestionType.SINGLE_CHOICE_MATRIX))
                .map(surveyQuestion -> processNonMatrixQuestion(surveyQuestion,
                                                                allNonMatrixQuestionsResponseCountsList,
                                                                allQuestionsNotApplicableCountList,
                                                                allQuestionsOtherCountList,
                                                                allOrderingQuestionsResponseScoresList))
                .peek(surveyQuestionStat -> addUserAnswerToNonMatrixQuestion(surveyQuestionStat,
                                                                             userSurveyResponse))
                .toList();

        return Stream
                .of(matrixQuestionStats,
                    nonMatrixQuestionStats)
                .flatMap(List::stream)
                .sorted(Comparator.comparing(questionStats -> surveyQuestionsModel.getQuestionIndex((questionStats
                        .getQuestion()
                        .getId()))))
                .toList();

    }

    void addUserAnswerToNonMatrixQuestion(SurveyQuestionStats surveyQuestionStat, SurveyResponseDocument surveyResponseDocument) {
        if (Objects.isNull(surveyResponseDocument))
            return;

        SurveyQuestionAnswer userAnswer = surveyResponseDocument
                .getAnswers()
                .stream()
                .filter(answer -> answer
                        .getQuestion()
                        .id()
                        .equals(surveyQuestionStat
                                        .getQuestion()
                                        .getId()))
                .findFirst()
                .orElse(null);

        surveyQuestionStat.setUserAnswer(userAnswer);
    }

    void addUserAnswerToMatrixQuestion(MatrixSubQuestionStats matrixSubQuestionStat, SurveyQuestion parentQuestion,
                                       SurveyResponseDocument surveyResponseDocument) {
        if (Objects.isNull(surveyResponseDocument))
            return;

        MatrixSubQuestionAnswer userAnswer = surveyResponseDocument
                .getAnswers()
                .stream()
                .filter(answer -> answer
                        .getQuestion()
                        .id()
                        .equals(parentQuestion.getId()))
                .findFirst()
                .flatMap(answer -> answer
                        .getMatrixSubQuestionAnswers()
                        .stream()
                        .filter(matrixSubQuestionAnswer -> matrixSubQuestionAnswer
                                .getQuestion()
                                .id()
                                .equals(matrixSubQuestionStat
                                                .getQuestion()
                                                .getId()))
                        .findFirst())
                .orElse(null);

        matrixSubQuestionStat.setUserAnswer(userAnswer);
    }

    MatrixSubQuestionStats processMatrixSubQuestion(SurveyQuestion parentQuestion, MatrixSubQuestion matrixSubQuestion,
                                                    List<ResponseOptionCounts> responseOptionCountsList) {
        Optional<ResponseOptionCounts> responseOptionCounts = responseOptionCountsList
                .stream()
                .filter(optionCounts -> optionCounts
                        .questionId()
                        .equals(parentQuestion.getId() + '.' + matrixSubQuestion.getId()))
                .findFirst();

        long totalOptionResponses = responseOptionCounts
                .map(ResponseOptionCounts::totalResponses)
                .orElse(0L);

        List<ResponseOptionCount> responseOptionCountList = responseOptionCounts
                .map(ResponseOptionCounts::options)
                .orElse(List.of());

        List<ResponseOptionStats> responseOptionStats = parentQuestion
                .getResponseOptions()
                .stream()
                .map(responseOption -> calculateResponseOptionStats(responseOption,
                                                                    responseOptionCountList,
                                                                    List.of(),
                                                                    totalOptionResponses))
                .toList();

        MatrixSubQuestionStats.MatrixSubQuestionStatsBuilder matrixSubQuestionStatsBuilder = MatrixSubQuestionStats
                .builder()
                .question(matrixSubQuestion)
                .totalResponses(totalOptionResponses)
                .responseOptionsStats(responseOptionStats);

        if (parentQuestion.isCalculateMedian() && responseOptionCounts.isPresent()) {
            double median = getMedian(responseOptionCounts.get());
            matrixSubQuestionStatsBuilder.median(median);
            DecimalFormat df = new DecimalFormat("#.##");
            matrixSubQuestionStatsBuilder.medianAsPercentageString(df.format(median / parentQuestion.getResponseOptionsCount() * 100) + '%');
        }

        return matrixSubQuestionStatsBuilder.build();
    }

    SurveyQuestionStats processNonMatrixQuestion(SurveyQuestion surveyQuestion, List<ResponseOptionCounts> allQuestionsResponseCountsList,
                                                 List<NotApplicableCount> allQuestionsNotApplicableCountList, List<OtherCount> allQuestionsOtherCountList,
                                                 List<ResponseOptionScores> allOrderingQuestionsResponseScoresList) {

        SurveyQuestionStats.SurveyQuestionStatsBuilder surveyQuestionStatsBuilder = SurveyQuestionStats
                .builder()
                .question(surveyQuestion);

        List<ResponseOption> responseOptions = surveyQuestion.getResponseOptions();

        // Get the response counts for the question
        Optional<ResponseOptionCounts> responseOptionCounts = allQuestionsResponseCountsList
                .stream()
                .filter(optionCounts -> optionCounts
                        .questionId()
                        .equals(surveyQuestion.getId()))
                .findFirst();

        // Get the total number of responses for the question
        long totalOptionResponses = responseOptionCounts
                .map(ResponseOptionCounts::totalResponses)
                .orElse(0L);

        // Get the response counts for the question
        List<ResponseOptionCount> responseOptionCountList = responseOptionCounts
                .map(ResponseOptionCounts::options)
                .orElse(List.of());

        // Get the not applicable count for the question
        long notApplicableCount = allQuestionsNotApplicableCountList
                .stream()
                .filter(notApplicableCount1 -> notApplicableCount1
                        .questionId()
                        .equals(surveyQuestion.getId()))
                .findFirst()
                .map(NotApplicableCount::count)
                .orElse(0L);
        surveyQuestionStatsBuilder.notApplicableCount(notApplicableCount);

        // Get the other count for the question
        long otherCount = allQuestionsOtherCountList
                .stream()
                .filter(otherCount1 -> otherCount1
                        .questionId()
                        .equals(surveyQuestion.getId()))
                .findFirst()
                .map(OtherCount::count)
                .orElse(0L);
        surveyQuestionStatsBuilder.otherCount(otherCount);

        // get the response scores for the question
        Optional<ResponseOptionScores> responseOptionScores = allOrderingQuestionsResponseScoresList
                .stream()
                .filter(optionScores -> optionScores
                        .questionId()
                        .equals(surveyQuestion.getId()))
                .findFirst();
        List<ResponseOptionScore> responseOptionScoreList = responseOptionScores
                .map(ResponseOptionScores::options)
                .orElse(List.of());


        // Calculate the total number of responses for the question
        long totalResponses = totalOptionResponses + notApplicableCount + otherCount;
        surveyQuestionStatsBuilder.totalResponses(totalResponses);
        surveyQuestionStatsBuilder.notApplicablePercentage((double) notApplicableCount / totalResponses * 100);
        surveyQuestionStatsBuilder.otherPercentage((double) otherCount / totalResponses * 100);

        // Calculate the response option stats for the question
        List<ResponseOptionStats> responseOptionStats = new ArrayList<>(responseOptions
                                                                                .stream()
                                                                                .map(responseOption -> calculateResponseOptionStats(responseOption,
                                                                                                                                    responseOptionCountList,
                                                                                                                                    responseOptionScoreList,
                                                                                                                                    totalOptionResponses))
                                                                                .toList());

        if (surveyQuestion.getType() == QuestionType.CHOICE_ORDERING) {
            responseOptionStats.sort(Comparator
                                             .comparing(ResponseOptionStats::score)
                                             .reversed());
        }

        surveyQuestionStatsBuilder.responseOptionsStats(responseOptionStats);

        // Calculate the median for the question
        if (surveyQuestion.isCalculateMedian() && responseOptionCounts.isPresent()) {
            double median = getMedian(responseOptionCounts.get());
            surveyQuestionStatsBuilder.median(median);
            DecimalFormat df = new DecimalFormat("#.##");
            surveyQuestionStatsBuilder.medianAsPercentageString(df.format(median / surveyQuestion.getResponseOptionsCount() * 100) + '%');
        }

        return surveyQuestionStatsBuilder.build();
    }


    ResponseOptionStats calculateResponseOptionStats(ResponseOption responseOption, List<ResponseOptionCount> responseOptionCountList,
                                                     List<ResponseOptionScore> responseOptionScoreList, long totalOptionResponses) {

        Optional<ResponseOptionCount> responseOptionCount = responseOptionCountList
                .stream()
                .filter(optionCount -> optionCount
                        .optionId()
                        .equals(responseOption.getId()))
                .findFirst();

        Optional<ResponseOptionScore> responseOptionScore = responseOptionScoreList
                .stream()
                .filter(optionScore -> optionScore
                        .optionId()
                        .equals(responseOption.getId()))
                .findFirst();

        long optionCount = responseOptionCount
                .map(ResponseOptionCount::count)
                .orElse(0L);
        long optionScore = responseOptionScore
                .map(ResponseOptionScore::score)
                .orElse(0L);

        double percentage = (totalOptionResponses > 0) ? (double) optionCount / totalOptionResponses * 100 : 0;
        double scorePercentage = (totalOptionResponses > 0) ? (double) optionScore / totalOptionResponses * 100 : 0;

        return new ResponseOptionStats(responseOption.getId(),
                                       responseOption.getLabelList(),
                                       optionCount,
                                       percentage,
                                       optionScore,
                                       scorePercentage);

    }

    public double getMedian(ResponseOptionCounts responseOptionCounts) {
        DescriptiveStatistics descriptiveStatistics = new DescriptiveStatistics();
        responseOptionCounts
                .options()
                .forEach(responseOptionCount -> {
                    int optionIdValue = Integer.parseInt(responseOptionCount.optionId());

                    Stream
                            .generate(() -> optionIdValue)
                            .limit(responseOptionCount.count())
                            .forEach(descriptiveStatistics::addValue);
                });

        return descriptiveStatistics.getPercentile(50);
    }
}
