package com.cisco.gctechops.wellnesshub.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class DataMatchRequestDto  {
    String IID;
    String SERIES;
    String SEX;
    String AGE;
    String EDUC;
    String P_EDUC;
    String EMP;
    String INCOME;
    String AREA;
    String INDUSTRY;
    String FIRM_SIZE;
    String TYPE;
    String UNIT;
    String MEASURE;
}
