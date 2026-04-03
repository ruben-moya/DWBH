package com.cisco.gctechops.wellnesshub.repository;

import com.cisco.gctechops.wellnesshub.documents.SurveyResponseDocument;
import com.cisco.gctechops.wellnesshub.records.NotApplicableCount;
import com.cisco.gctechops.wellnesshub.records.OtherCount;
import com.cisco.gctechops.wellnesshub.records.ResponseOptionCounts;
import com.cisco.gctechops.wellnesshub.records.ResponseOptionScores;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SurveyResponseRepository extends MongoRepository<SurveyResponseDocument, ObjectId> {

    @Query("{ 'downloadToken' : ?0 }")
    Optional<SurveyResponseDocument> findByDownloadToken(String downloadToken);

    @Aggregation({
            "{$unwind :  {'path':  '$answers'}}",
            "{$match : { 'answers.question.area' : 'SURVEY', 'answers.question.type': {$ne: 'SINGLE_CHOICE_MATRIX'} }}",
            "{$unwind :  {'path':  '$answers.selectedOptionIds'}}",
            "{$group:  {  '_id':  {'questionId': '$answers.question._id', 'selectedOptionId': '$answers.selectedOptionIds'}, 'count': { $sum: 1 } }}",
            "{$sort: { '_id.questionId': 1, '_id.selectedOptionId': 1}}",
            "{$group:  {  '_id':  '$_id.questionId', 'options': { $push: { 'optionId': '$_id.selectedOptionId', 'count': '$count' }}, 'totalResponses': { $sum: '$count' }}}",
            "{$sort: { '_id': 1} }",
            "{$project: { 'questionId': '$_id', 'options': 1, 'totalResponses': 1, '_id':  0}}",
    })
    List<ResponseOptionCounts> getResponseOptionCountsForNonMatrixQuestions();

    @Aggregation(pipeline = {
            "{ '$unwind': { 'path': '$answers' } }",
            "{ '$match': { 'answers.question.area': 'SURVEY', 'answers.question.type': { '$eq': 'CHOICE_ORDERING' } } }",
            "{ '$addFields': { 'optionsCount': { '$size': '$answers.selectedOptionIds' } } }",
            "{ '$unwind': { 'path': '$answers.selectedOptionIds', 'includeArrayIndex': 'optionIndex' } }",
            "{ '$group': { '_id': { 'questionId': '$answers.question._id', 'selectedOptionId': '$answers.selectedOptionIds' }, 'score': { '$sum': { '$subtract': ['$optionsCount', '$optionIndex'] } }, 'count': { '$sum': 1 } } }",
            "{ '$sort': { '_id.questionId': 1, '_id.selectedOptionId': 1 } }",
            "{ '$group': { '_id': '$_id.questionId', 'options': { '$push': { 'optionId': '$_id.selectedOptionId', 'score': '$score' } }, 'totalResponses': { '$sum': '$count' } } }",
            "{ '$sort': { '_id': 1 } }",
            "{ '$project': { 'questionId': '$_id', 'options': 1, 'totalResponses': 1, '_id': 0 } }"
    })
    List<ResponseOptionScores> getResponseOptionScoresForOrderingQuestions();

    @Aggregation({
            "{$unwind :  {'path':  '$answers'}}",
            "{$match : { 'answers.question.area' : 'SURVEY', 'answers.question.type': 'SINGLE_CHOICE_MATRIX' }}",
            "{$unwind :  {'path':  '$answers.matrixSubQuestionAnswers'}}",
            "{$unwind :  {'path':  '$answers.matrixSubQuestionAnswers.selectedOptionIds'}}",
            "{$group:  {  '_id':  {'parentQuestionId': '$answers.question._id', 'questionId': '$answers.matrixSubQuestionAnswers.question._id', 'selectedOptionId': '$answers.matrixSubQuestionAnswers.selectedOptionIds'}, 'count': { $sum: 1 } }}",
            "{$sort: { '_id.parentQuestionId': 1, '_id.questionId':1, '_id.selectedOptionId': 1}}",
            "{$group:  {  '_id':  {'parentQuestionId': '$_id.parentQuestionId', 'questionId': '$_id.questionId'}, 'options': { $push: { 'optionId': '$_id.selectedOptionId', 'count': '$count' }}, 'totalResponses': { $sum: '$count' }}}",
            "{$sort: { '_id.parentQuestionId': 1, '_id.questionId': 1} }",
            "{$project: { 'questionId': {$concat: ['$_id.parentQuestionId', '.', '$_id.questionId']}, 'options': 1, 'totalResponses': 1, '_id':  0}}",
    })
    List<ResponseOptionCounts> getResponseOptionCountsForMatrixQuestions();

    @Aggregation({
            "{$unwind :  {'path':  '$answers'}}",
            "{$match : { 'answers.question.area' : 'SURVEY', 'answers.question.includeNotApplicable': true, 'answers.notApplicable':  true}}",
            "{$group:  {  '_id':  {'questionId': '$answers.question._id' }, 'count': { $sum: 1 } }}",
            "{$sort: { '_id.questionId': 1}}",
            "{$project: { 'questionId': '$_id.questionId', 'count':  1, '_id':  0} }",
    })
    List<NotApplicableCount> getNotApplicableCounts();

    @Aggregation({
            "{$unwind :  {'path':  '$answers'}}",
            "{$match : { 'answers.question.area' : 'SURVEY', 'answers.question.includeOther': true, 'answers.other':  true}}",
            "{$group:  {  _id:  {'questionId': '$answers.question._id' }, 'count': { $sum: 1 } }}",
            "{$sort: { '_id.questionId': 1}}",
            "{$project: { 'questionId': '$_id.questionId', 'count':  1, '_id':  0} }",
    })
    List<OtherCount> getOtherCounts();
}
