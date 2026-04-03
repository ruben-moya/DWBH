package com.cisco.gctechops.wellnesshub.repository;

import com.cisco.gctechops.wellnesshub.documents.DataDocument;
import com.cisco.gctechops.wellnesshub.records.Locations;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DataRepository extends MongoRepository<DataDocument, ObjectId> {
    @Aggregation({
            "{ $match:  { IID : ?0, SERIES: ?1, EDUC: ?2, P_EDUC: ?3, SEX: ?4, AGE: ?5, INCOME: ?6, EMP: ?7, AREA: ?8, INDUSTRY: ?9, FIRM_SIZE: ?10, TYPE: ?11, UNIT: ?12, MEASURE:  ?13}}",
            "{ $sort: { 'LOCATION': 1, 'obsTime': -1}}",
            "{ $group: {_id: '$LOCATION', mostRecentDocument: { $first: '$$ROOT' }}}",
            "{ $replaceRoot: { newRoot: '$mostRecentDocument' }}",
            "{ $sort: { 'obsValue': 1}}"
    })
    List<DataDocument> aggregateLatestBy(String indicator, String series, String education, String parentEducation, String sex, String age,
                                         String income, String emp, String area, String industry, String firmSize, String type, String unit, String measure);

}
