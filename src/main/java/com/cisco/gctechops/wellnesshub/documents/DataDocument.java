package com.cisco.gctechops.wellnesshub.documents;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Getter
@Setter
@Document(collection = "data")
@CompoundIndexes({
        @CompoundIndex(def = "{'IID': 1, 'SERIES': 1, 'EDUC': 1, 'P_EDUC': 1, 'SEX': 1, 'AGE': 1, 'INCOME': 1, 'EMP': 1, 'AREA': 1, 'INDUSTRY': 1, 'FIRM_SIZE': 1, 'TYPE': 1, 'UNIT': 1, 'MEASURE': 1}", name = "all_1"),
})
public class DataDocument {
    @MongoId
    private ObjectId id;

    @Field("ROW")
    private String rowId;

    @Field("SOURCE")
    private String source;

    @Field("WBD")
    private String dimensionId;

    @Field("IID")
    private String indicatorId;

    @Field("LOCATION")
    private String locationId;

    @Field("obsTime")
    private String observationTime;

    @Field("obsStatus")
    private String observationStatus;

    @Field("obsValue")
    private Number observationValue;

    @Field("SEX")
    private String sexId;

    @Field("AGE")
    private String ageId;

    @Field("EDUC")
    private String educationId;

    @Field("P_EDUC")
    private String pEducationId;

    @Field("EMP")
    private String empId;

    @Field("INCOME")
    private String incomeId;

    @Field("AREA")
    private String areaId;

    @Field("INDUSTRY")
    private String industryId;

    @Field("FIRM_SIZE")
    private String firmSizeId;

    @Field("SERIES")
    private String seriesId;
}
